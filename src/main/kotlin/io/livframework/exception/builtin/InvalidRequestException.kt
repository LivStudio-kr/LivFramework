package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class InvalidRequestException : LivException(
    HttpStatus.BAD_REQUEST,
    "Invalid request",
)
