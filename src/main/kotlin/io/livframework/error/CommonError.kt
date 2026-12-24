package io.livframework.error

import org.springframework.http.HttpStatus

enum class CommonError(
    override val status: HttpStatus,
    override val message: String,
) : ErrorCode {
    INVALID_EMAIL(HttpStatus.BAD_REQUEST, "Invalid email address"),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "Invalid password"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Access denied"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    CONFLICT(HttpStatus.CONFLICT, "Resource conflict"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

    override val code: String get() = name
}
