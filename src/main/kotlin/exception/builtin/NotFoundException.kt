package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class NotFoundException(message: String? = null) : LivException(HttpStatus.NOT_FOUND, message)
