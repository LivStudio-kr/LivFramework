package io.livframework.exception.builtin

import io.livframework.exception.LivException
import org.springframework.http.HttpStatus

class UnauthorizedException : LivException(
    HttpStatus.UNAUTHORIZED,
    "Authentication required",
)
