package kr.livstudio.framework.web.response

import kr.livstudio.framework.exception.LivException

data class ApiResponse<out T>(
    val success: Boolean,
    val data: T?,
    val exception: ExceptionInfo?,
) {
    data class ExceptionInfo(val code: Int, val message: String? = null)

    init {
        require(if (success) exception == null else data == null && exception != null) {
            "Inconsistent response"
        }
    }

    companion object {
        fun <T> success(data: T) = ApiResponse(true, data, null)

        fun failure(exception: LivException): ApiResponse<Nothing> =
            ApiResponse(false, null, ExceptionInfo(exception.status.value(), exception.message))
    }
}
