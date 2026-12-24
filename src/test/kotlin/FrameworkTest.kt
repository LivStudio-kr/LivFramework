package kr.livstudio.framework

import kr.livstudio.framework.domain.Email
import kr.livstudio.framework.domain.Password
import kr.livstudio.framework.exception.builtin.ConflictException
import kr.livstudio.framework.exception.builtin.InvalidRequestException
import kr.livstudio.framework.web.advice.ApiExceptionHandler
import kr.livstudio.framework.web.request.CredentialsRequest
import kr.livstudio.framework.web.response.ApiResponse
import java.time.Instant

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper

class FrameworkTest {
    private val mapper = JsonMapper.builder().build()

    @Test
    fun convertsCredentialsOnlyAfterReadingTheRequest() {
        val request = mapper.readValue(
            """{"email":" User@EXAMPLE.COM ","password":"Cafe123!"}""",
            CredentialsRequest::class.java,
        )
        assertEquals(" User@EXAMPLE.COM ", request.email)
        assertEquals("user@example.com", Email(request.email).value)
        assertEquals("Cafe123!", request.password)
        assertEquals("Cafe123!", Password(request.password).value)
        assertFalse(request.toString().contains("Cafe"))
        assertEquals("""{"email":" User@EXAMPLE.COM "}""", mapper.writeValueAsString(request))
    }

    @Test
    fun rejectsInvalidCredentialsWithTheSameException() {
        for (json in listOf("{}", """{"email":"bad","password":" "}""")) {
            val request = mapper.readValue(json, CredentialsRequest::class.java)
            assertThrows(InvalidRequestException::class.java) { Email(request.email) }
            assertThrows(InvalidRequestException::class.java) { Password(request.password) }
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
            assertThrows(InvalidRequestException::class.java) { Email(input) }
        }
    }

    @Test
    fun acceptsPasswordsWithOrWithoutSpecialCharactersAndMasksOutput() {
        assertEquals("Abcdef12", Password("Abcdef12").value)
        val maxLength = "Ab1" + "a".repeat(61)
        assertEquals(maxLength, Password(maxLength).value)
        val password = Password("Ab1@!@!!")
        assertEquals("Ab1@!@!!", password.value)
        assertEquals("[PROTECTED]", password.toString())
        assertEquals("\"[PROTECTED]\"", mapper.writeValueAsString(password))
    }

    @Test
    fun returnsSpecificBadRequestMessagesForPasswordViolations() {
        val handler = ApiExceptionHandler()
        val cases = mapOf(
            null to "PASSWORD_TOO_SHORT",
            "" to "PASSWORD_TOO_SHORT",
            "Abcdef1" to "PASSWORD_TOO_SHORT",
            ("Ab1" + "a".repeat(62)) to "PASSWORD_TOO_LONG",
            "abcdef12" to "PASSWORD_MISSING_UPPERCASE",
            "ABCDEF12" to "PASSWORD_MISSING_LOWERCASE",
            "Abcdef@!" to "PASSWORD_MISSING_NUMBER",
            "Abcdef1#" to "PASSWORD_INVALID",
        )
        for ((input, message) in cases) {
            val exception = assertThrows(InvalidRequestException::class.java) { Password(input) }
            val response = handler.handle(exception)
            assertEquals(400, response.statusCode.value())
            assertEquals(message, response.body?.message)
        }
        for (input in listOf("Abcdef1 ", "Abcdef1가", "Abcdef1\n", "Abcdef1_")) {
            val exception = assertThrows(InvalidRequestException::class.java) { Password(input) }
            assertEquals("PASSWORD_INVALID", exception.message)
        }
    }

    @Test
    fun serializesSuccessWithTimestamp() {
        val response = ApiResponse(
            code = 200,
            message = "OK",
            timestamp = Instant.parse("2026-01-01T00:00:00Z"),
            content = "ok",
        )
        val json = mapper.valueToTree<tools.jackson.databind.JsonNode>(response)
        assertEquals(setOf("code", "message", "timestamp", "content"), json.propertyNames().toSet())
        assertEquals(200, json.get("code").asInt())
        assertEquals("OK", json.get("message").asString())
        assertEquals(response.timestamp, Instant.parse(json.get("timestamp").asString()))
        assertEquals("ok", json.get("content").asString())
    }

    @Test
    fun mapsLivExceptionsToHttpResponses() {
        val handler = ApiExceptionHandler()
        val response = handler.handle(ConflictException())
        assertEquals(409, response.statusCode.value())
        val json = mapper.valueToTree<tools.jackson.databind.JsonNode>(response.body)
        assertEquals(setOf("code", "message", "timestamp", "content"), json.propertyNames().toSet())
        assertEquals(409, json.get("code").asInt())
        assertEquals("Conflict", json.get("message").asString())
        assertTrue(json.get("content").isNull)
        val custom = handler.handle(ConflictException("Already registered"))
        assertEquals("Already registered", custom.body?.message)
        assertEquals(400, handler.invalidRequest().body?.code)
    }
}
