package com.a.server.data.local.jwt

import com.a.server.domain.model.authentication.TokenType
import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date
import kotlin.time.Clock

class JwtApiImpl(
    private val secret: String,
    private val issuer: String,
    private val audience: String
): JwtApi {

    private val algorithm = Algorithm.HMAC256(secret)

    override val verifier: JWTVerifier = JWT
        .require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()

    override fun generateToken(
        userId: String,
        tokenType: TokenType
    ): String {
        val now = Clock.System.now().toEpochMilliseconds()

        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withExpiresAt(Date(now + tokenType.duration))
            .sign(algorithm)
    }

}