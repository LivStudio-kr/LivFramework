package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class InternalServerException : LivException(
    HttpStatus.INTERNAL_SERVER_ERROR,
    "Internal server error",
)
