package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class ConflictException : LivException(
    HttpStatus.CONFLICT,
    "Resource conflict",
)
