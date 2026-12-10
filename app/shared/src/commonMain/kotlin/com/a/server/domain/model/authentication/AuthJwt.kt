package com.a.server.domain.model.authentication

data class AuthJwt(
    val secret: String = "",
    val issuer: String = "",
    val audience: String = ""
)
