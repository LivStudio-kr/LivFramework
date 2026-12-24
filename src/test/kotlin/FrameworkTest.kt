package kr.livstudio.framework

import kr.livstudio.framework.domain.Email
import kr.livstudio.framework.domain.Password
import kr.livstudio.framework.exception.builtin.ConflictException
import kr.livstudio.framework.exception.builtin.InvalidEmailException
import kr.livstudio.framework.exception.builtin.InvalidPasswordException
import kr.livstudio.framework.web.advice.ApiExceptionHandler
import kr.livstudio.framework.web.request.CredentialsRequest
import kr.livstudio.framework.web.response.ApiResponse

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper

class FrameworkTest {
    private val mapper = JsonMapper.builder().build()

    @Test
    fun convertsCredentialsOnlyAfterReadingTheRequest() {
        val request = mapper.readValue(
            """{"email":" User@EXAMPLE.COM ","password":" Cafe\u0301 "}""",
            CredentialsRequest::class.java,
        )
        assertEquals(" User@EXAMPLE.COM ", request.email)
        assertEquals("user@example.com", Email(request.email).value)
        assertEquals(" Cafe\u0301 ", request.password)
        assertEquals(" Café ", Password(request.password).value)
        assertFalse(request.toString().contains("Cafe"))
        assertEquals("""{"email":" User@EXAMPLE.COM "}""", mapper.writeValueAsString(request))
    }

    @Test
    fun reportsFieldErrorsDuringExplicitConversion() {
        for (json in listOf("{}", """{"email":"bad","password":" "}""")) {
            val request = mapper.readValue(json, CredentialsRequest::class.java)
            assertThrows(InvalidEmailException::class.java) { Email(request.email) }
            assertThrows(InvalidPasswordException::class.java) { Password(request.password) }
        }
    }

    @Test
    fun preventsImplicitStringConversion() {
        assertThrows(tools.jackson.databind.exc.InvalidDefinitionException::class.java) {
            mapper.readValue("\"user@example.com\"", Email::class.java)
        }
        assertThrows(tools.jackson.databind.exc.InvalidDefinitionException::class.java) {
            mapper.readValue("\"secret\"", Password::class.java)
        }
    }

    @Test
    fun normalizesEmailWithoutCheckingDotPlacement() {
        val email = Email("  User.9@EXAMPLE.COM ")
        assertEquals("user.9@example.com", email.value)
        assertEquals("\"user.9@example.com\"", mapper.writeValueAsString(email))
        assertEquals("a..b@site.", Email("a..b@site.").value)
        assertEquals("a@b", Email("a@b").value)
        assertEquals(126, Email("a".repeat(124) + "@b").value.length)
    }

    @Test
    fun rejectsMalformedAddresses() {
        for (input in listOf(
            null, "", "abc", "@site", "a@", "a@@site.io", "a@-site.io",
            "a+b@site.io", "a_b@site.io", "a b@site.io", "K@site.io", "a".repeat(125) + "@b",
        )) {
            assertThrows(InvalidEmailException::class.java) { Email(input) }
        }
    }

    @Test
    fun preservesPasswordWhitespaceAndMasksOutput() {
        val password = Password(" Cafe\u0301 ")
        assertEquals(" Café ", password.value)
        assertEquals("[REDACTED]", password.toString())
        assertEquals("\"[REDACTED]\"", mapper.writeValueAsString(password))
        assertThrows(InvalidPasswordException::class.java) { Password("  ") }
        assertThrows(InvalidPasswordException::class.java) { Password(null) }
    }

    @Test
    fun mapsLivExceptionsToHttpResponses() {
        val response = ApiExceptionHandler().handle(ConflictException())
        assertEquals(409, response.statusCode.value())
        assertEquals(ApiResponse.failure(ConflictException()), response.body)
        assertEquals(409, response.body?.exception?.code)
        val json = mapper.valueToTree<tools.jackson.databind.JsonNode>(response.body)
        assertTrue(json.at("/exception/code").isInt)
        assertEquals(409, json.at("/exception/code").asInt())
        assertTrue(json.at("/exception/message").isNull)
        val custom = ApiResponse.failure(ConflictException("Already registered"))
        assertEquals("Already registered", custom.exception?.message)
        assertFalse(json.has("error"))
        assertEquals(400, ApiExceptionHandler().invalidRequest().body?.exception?.code)
        assertEquals(400, ApiResponse.failure(InvalidEmailException()).exception?.code)
        assertEquals(400, ApiResponse.failure(InvalidPasswordException()).exception?.code)
        assertTrue(ApiResponse.success("ok").success)
    }
}
