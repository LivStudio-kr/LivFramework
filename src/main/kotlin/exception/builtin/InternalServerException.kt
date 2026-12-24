package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class InternalServerException(message: String? = null) : LivException(HttpStatus.INTERNAL_SERVER_ERROR, message)
