package com.a.server.domain.model.authentication

data class JwtConfigurationModel(
    val secret: String = "",
    val issuer: String = "",
    val audience: String = ""
)
