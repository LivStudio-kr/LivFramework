package io.livframework.domain

import io.livframework.error.ApiException
import io.livframework.error.CommonError

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonValue
import java.text.Normalizer

class Password @JsonCreator(mode = JsonCreator.Mode.DISABLED) constructor(input: String?) {
    @get:JsonIgnore
    val value: String

    init {
        if (input == null || input.all { Character.isWhitespace(it) }) {
            throw ApiException(CommonError.INVALID_PASSWORD)
        }
        value = Normalizer.normalize(input, Normalizer.Form.NFC)
    }

    @JsonValue
    override fun toString() = "[REDACTED]"

    override fun equals(other: Any?) = other is Password && value == other.value
    override fun hashCode() = value.hashCode()
}
