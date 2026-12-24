package io.livframework

import io.livframework.domain.Email
import io.livframework.domain.Password
import io.livframework.error.ApiException
import io.livframework.error.CommonError
import io.livframework.web.advice.ApiExceptionHandler
import io.livframework.web.request.CredentialsRequest
import io.livframework.web.response.ApiResponse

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
            val emailError = assertThrows(ApiException::class.java) { Email(request.email) }
            val passwordError = assertThrows(ApiException::class.java) { Password(request.password) }
            assertEquals(CommonError.INVALID_EMAIL, emailError.error)
            assertEquals(CommonError.INVALID_PASSWORD, passwordError.error)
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
            val exception = assertThrows(ApiException::class.java) { Email(input) }
            assertEquals(CommonError.INVALID_EMAIL, exception.error)
        }
    }

    @Test
    fun preservesPasswordWhitespaceAndMasksOutput() {
        val password = Password(" Cafe\u0301 ")
        assertEquals(" Café ", password.value)
        assertEquals("[REDACTED]", password.toString())
        assertEquals("\"[REDACTED]\"", mapper.writeValueAsString(password))
        assertThrows(ApiException::class.java) { Password("  ") }
        assertThrows(ApiException::class.java) { Password(null) }
    }

    @Test
    fun mapsApiErrorsToHttpResponses() {
        val response = ApiExceptionHandler().handle(ApiException(CommonError.CONFLICT))
        assertEquals(409, response.statusCode.value())
        assertEquals(ApiResponse.failure(CommonError.CONFLICT), response.body)
        assertEquals("CONFLICT", response.body?.error?.code)
        assertTrue(ApiResponse.success("ok").success)
    }
}
