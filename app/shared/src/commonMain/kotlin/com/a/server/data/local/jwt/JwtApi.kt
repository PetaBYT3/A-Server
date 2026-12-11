package com.a.server.data.local.jwt

import com.a.server.domain.model.authentication.TokenType
import com.auth0.jwt.JWTVerifier

interface JwtApi {

    val verifier: JWTVerifier

    fun generateToken(userId: String, tokenType: TokenType): String

}