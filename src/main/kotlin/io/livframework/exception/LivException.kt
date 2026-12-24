package io.livframework.exception

import org.springframework.http.HttpStatus

abstract class LivException(
    val status: HttpStatus,
    override val message: String,
) : RuntimeException(message)
