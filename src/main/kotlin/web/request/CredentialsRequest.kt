package kr.livstudio.framework.web.request

import com.fasterxml.jackson.annotation.JsonProperty

@JvmRecord
data class CredentialsRequest(
    val email: String?,
    @get:JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    val password: String?,
) {
    override fun toString() = "CredentialsRequest(email=$email, password=[REDACTED])"
}
