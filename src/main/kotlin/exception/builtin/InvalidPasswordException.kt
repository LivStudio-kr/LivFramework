package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class InvalidPasswordException(message: String? = null) : LivException(HttpStatus.BAD_REQUEST, message)
