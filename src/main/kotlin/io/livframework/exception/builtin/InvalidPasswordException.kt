package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class InvalidPasswordException : LivException(
    HttpStatus.BAD_REQUEST,
    "Invalid password",
)
