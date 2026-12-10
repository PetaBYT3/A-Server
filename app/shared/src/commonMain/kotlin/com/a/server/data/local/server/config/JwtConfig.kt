package com.a.server.data.local.server.config

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import org.koin.core.annotation.Single
import java.util.Date
import kotlin.time.Clock

@Single
class JwtConfig(
    val secret: String = "ambatubas",
    val issuer: String = "a-server",
    val audience: String = "a-server-clients",
    val expiresInMs: Long = 3_600_000L
) {

    private val algorithm: Algorithm = Algorithm.HMAC256(secret)

    val verifier: JWTVerifier = JWT
        .require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()

    fun generateToken(userId: String, email: String): String {
        val now = Clock.System.now().toEpochMilliseconds()

        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withClaim("email", email)
            .withExpiresAt(Date(now + expiresInMs))
            .sign(algorithm)
    }

}