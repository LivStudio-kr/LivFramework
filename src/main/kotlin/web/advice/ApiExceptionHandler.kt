package kr.livstudio.framework.web.advice

import kr.livstudio.framework.exception.LivException
import kr.livstudio.framework.exception.builtin.InvalidRequestException
import kr.livstudio.framework.web.response.ApiResponse

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(LivException::class)
    fun handle(exception: LivException): ResponseEntity<ApiResponse<Nothing?>> {
        return ResponseEntity.status(exception.status).body(
            ApiResponse(
                code = exception.status.value(),
                message = exception.message ?: exception.status.reasonPhrase,
                timestamp = Instant.now(),
                content = null,
            )
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentNotValidException::class)
    fun invalidRequest() = handle(InvalidRequestException())
}
