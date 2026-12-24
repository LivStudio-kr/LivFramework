package kr.livstudio.framework.exception

import org.springframework.http.HttpStatus

abstract class LivException(
    val status: HttpStatus,
    message: String? = null,
) : RuntimeException(message)
