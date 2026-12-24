package kr.livstudio.framework.web.response

import java.time.Instant

data class ApiResponse<out T>(
    val code: Int,
    val message: String,
    val timestamp: Instant,
    val content: T,
)
