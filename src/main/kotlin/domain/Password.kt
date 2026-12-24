package kr.livstudio.framework.domain

import kr.livstudio.framework.exception.builtin.InvalidRequestException

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonValue

class Password @JsonCreator(mode = JsonCreator.Mode.DISABLED) constructor(input: String?) {
    @get:JsonIgnore
    val value: String

    init {
        when {
            input == null || input.length < 8 ->
                throw InvalidRequestException("PASSWORD_TOO_SHORT")
            input.length > 64 ->
                throw InvalidRequestException("PASSWORD_TOO_LONG")
            !UPPERCASE.containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_UPPERCASE")
            !LOWERCASE.containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_LOWERCASE")
            !DIGIT.containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_NUMBER")
            !ALLOWED.matches(input) ->
                throw InvalidRequestException("PASSWORD_INVALID")
        }
        value = input
    }

    @JsonValue
    override fun toString() = "[PROTECTED]"

    override fun equals(other: Any?) = other is Password && value == other.value

    override fun hashCode() = value.hashCode()

    private companion object {
        val UPPERCASE = Regex("[A-Z]")
        val LOWERCASE = Regex("[a-z]")
        val DIGIT = Regex("[0-9]")
        val ALLOWED = Regex("[a-zA-Z0-9@!]+")
    }
}
