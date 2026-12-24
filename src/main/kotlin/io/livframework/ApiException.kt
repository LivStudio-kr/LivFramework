package io.livframework

open class ApiException(val error: ErrorCode) : RuntimeException(error.message)
