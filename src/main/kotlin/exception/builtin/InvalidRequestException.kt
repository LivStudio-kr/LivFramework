package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class InvalidRequestException(message: String? = null) : LivException(HttpStatus.BAD_REQUEST, message)
