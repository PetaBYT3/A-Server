package com.a.server.data.local.server.plugin

import com.a.server.data.local.server.response.BasicResponse
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.interfaces.DecodedJWT
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.response.respond
import io.ktor.util.AttributeKey

val DecodedJwtKey = AttributeKey<DecodedJWT>("DecodedJwtKey")

class JwtAuthPluginConfig {
    lateinit var verifierProvider: suspend () -> JWTVerifier
}

val jwtAuthPlugin = createApplicationPlugin(
    name = "JwtAuthPlugin",
    createConfiguration = ::JwtAuthPluginConfig
) {
    onCall { pipeLineCall ->
        val verifier = pluginConfig.verifierProvider()

        val authHeader = pipeLineCall.request.headers[HttpHeaders.Authorization]
        if (authHeader.isNullOrBlank() || !authHeader.startsWith("Bearer", true)) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = BasicResponse(
                    success = false,
                    message = "Headed Authorization Bearer needed"
                )
            )
            return@onCall
        }

        val token = authHeader.substringAfter("Bearer ", "").trim()
        if (token.isEmpty()) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = BasicResponse(
                    success = false,
                    message = "Bearer token empty"
                )
            )
            return@onCall
        }

        try {
            val decodedJwt = verifier.verify(token)
            pipeLineCall.attributes.put(DecodedJwtKey, decodedJwt)
        } catch (e: JWTVerificationException) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = BasicResponse(
                    success = false,
                    message = "Token invalid"
                )
            )
            return@onCall
        }
    }
}