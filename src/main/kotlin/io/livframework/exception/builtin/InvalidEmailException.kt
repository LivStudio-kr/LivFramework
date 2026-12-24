package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class InvalidEmailException : LivException(
    HttpStatus.BAD_REQUEST,
    "Invalid email address",
)
