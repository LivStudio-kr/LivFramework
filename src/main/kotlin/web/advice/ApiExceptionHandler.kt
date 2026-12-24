package kr.livstudio.framework.web.advice

import kr.livstudio.framework.exception.LivException
import kr.livstudio.framework.exception.builtin.InvalidRequestException
import kr.livstudio.framework.web.response.ApiResponse

import org.apache.commons.logging.LogFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.ServletRequestBindingException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.time.Instant

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
class ApiExceptionHandler {
    private val logger = LogFactory.getLog(ApiExceptionHandler::class.java)

    @ExceptionHandler(LivException::class)
    fun handle(exception: LivException): ResponseEntity<ApiResponse<Nothing?>> {
        val message = if (exception.status.is5xxServerError) {
            logger.error("Server error ${exception.status.value()}", exception)
            exception.status.reasonPhrase
        } else {
            exception.message ?: exception.status.reasonPhrase
        }
        return ResponseEntity.status(exception.status).body(
            ApiResponse(
                code = exception.status.value(),
                message = message,
                timestamp = Instant.now(),
                content = null,
            )
        )
    }

    @ExceptionHandler(
        HttpMessageNotReadableException::class,
        MethodArgumentNotValidException::class,
        ServletRequestBindingException::class,
        MethodArgumentTypeMismatchException::class,
    )
    fun invalidRequest() = handle(InvalidRequestException())
}
