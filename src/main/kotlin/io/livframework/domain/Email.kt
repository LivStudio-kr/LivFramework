package io.livframework.domain

import io.livframework.error.ApiException
import io.livframework.error.CommonError

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue

class Email @JsonCreator(mode = JsonCreator.Mode.DISABLED) constructor(input: String?) {
    @get:JsonValue
    val value: String

    init {
        val address = input?.trim { Character.isWhitespace(it) }.orEmpty()
        if (address.length > 126 || !ADDRESS.matches(address)) {
            throw ApiException(CommonError.INVALID_EMAIL)
        }
        value = address.lowercase()
    }

    override fun equals(other: Any?) = other is Email && value == other.value

    override fun hashCode() = value.hashCode()

    override fun toString() = value

    private companion object {
        val ADDRESS = Regex("[a-zA-Z0-9.]+@[a-zA-Z0-9.]+")
    }
}
