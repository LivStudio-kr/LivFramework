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
            !Regex("[A-Z]").containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_UPPERCASE")
            !Regex("[a-z]").containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_LOWERCASE")
            !Regex("[0-9]").containsMatchIn(input) ->
                throw InvalidRequestException("PASSWORD_MISSING_NUMBER")
            !Regex("[a-zA-Z0-9@!]+").matches(input) ->
                throw InvalidRequestException("PASSWORD_INVALID")
        }
        value = input
    }

    @JsonValue
    override fun toString() = "[PROTECTED]"

    override fun equals(other: Any?) = other is Password && value == other.value

    override fun hashCode() = value.hashCode()
}
