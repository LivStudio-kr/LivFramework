package io.livframework.web.advice

import io.livframework.error.ApiException
import io.livframework.error.CommonError
import io.livframework.error.ErrorCode
import io.livframework.web.response.ApiResponse

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun handle(exception: ApiException) = failure(exception.error)

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentNotValidException::class)
    fun invalidRequest() = failure(CommonError.INVALID_REQUEST)

    private fun failure(error: ErrorCode): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.status(error.status).body(ApiResponse.failure(error))
}
