package kr.livstudio.framework.exception.builtin

import kr.livstudio.framework.exception.LivException
import org.springframework.http.HttpStatus

class ConflictException(message: String? = null) : LivException(HttpStatus.CONFLICT, message)
