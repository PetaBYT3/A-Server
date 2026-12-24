package com.a.server.domain.model.dashboard

data class AuthenticationInfoModel(
    val secret: String,
    val issuer: String,
    val audience: String
) {
    companion object {
        fun createInitial(): AuthenticationInfoModel {
            return AuthenticationInfoModel(
                secret = "",
                issuer = "",
                audience = ""
            )
        }
    }
}
