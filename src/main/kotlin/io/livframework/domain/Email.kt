package io.livframework.domain

import io.livframework.error.ApiException
import io.livframework.error.CommonError

import com.fasterxml.jackson.annotation.JsonValue

class Email(input: String?) {
    @get:JsonValue
    val value: String

    init {
        val address = input?.trim { Character.isWhitespace(it) }.orEmpty()
        val local = address.substringBefore('@')
        val domain = address.substringAfter('@', "").lowercase()
        if (address.length > 254 || address.any { it.code >= 128 } ||
            !LOCAL.matches(local) || local.startsWith('.') || local.endsWith('.') ||
            ".." in local || '.' !in domain || domain.split('.').any { !LABEL.matches(it) }
        ) {
            throw ApiException(CommonError.INVALID_EMAIL)
        }
        value = "$local@$domain"
    }

    override fun equals(other: Any?) = other is Email && value == other.value
    override fun hashCode() = value.hashCode()
    override fun toString() = value

    private companion object {
        val LOCAL = Regex("[a-zA-Z0-9!#$%&'*+/=?^_`{|}~.-]{1,64}")
        val LABEL = Regex("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?")
    }
}
