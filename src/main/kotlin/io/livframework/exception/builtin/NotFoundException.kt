package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class NotFoundException : LivException(
    HttpStatus.NOT_FOUND,
    "Resource not found",
)
