package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class UnauthorizedException(message: String? = null) : LivException(HttpStatus.UNAUTHORIZED, message)
