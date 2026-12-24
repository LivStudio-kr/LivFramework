package io.livframework

import io.livframework.domain.Email
import io.livframework.domain.Password
import io.livframework.error.ApiException
import io.livframework.error.CommonError
import io.livframework.web.advice.ApiExceptionHandler
import io.livframework.web.response.ApiResponse

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper

class FrameworkTest {
    private val mapper = JsonMapper.builder().build()

    @Test
    fun normalizesDomainAndPreservesLocalPart() {
        val email = Email("  User+Tag@EXAMPLE.COM ")
        assertEquals("User+Tag@example.com", email.value)
        assertEquals("\"User+Tag@example.com\"", mapper.writeValueAsString(email))
    }

    @Test
    fun rejectsMalformedAddresses() {
        for (input in listOf(null, "", "a..b@site.io", "a@@site.io", "a@-site.io", "a@site.")) {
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
