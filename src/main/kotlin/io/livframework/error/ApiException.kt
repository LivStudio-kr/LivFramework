package io.livframework.error

open class ApiException(val error: ErrorCode) : RuntimeException(error.message)
