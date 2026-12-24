package io.livframework.web.response

import io.livframework.error.ErrorCode

data class ApiResponse<out T>(
    val success: Boolean,
    val data: T?,
    val error: Error?,
) {
    data class Error(val code: String, val message: String)

    init {
        require(if (success) error == null else data == null && error != null) {
            "Inconsistent response"
        }
    }

    companion object {
        fun <T> success(data: T) = ApiResponse(true, data, null)

        fun failure(error: ErrorCode): ApiResponse<Nothing> =
            ApiResponse(false, null, Error(error.code, error.message))
    }
}
