package com.a.server.data.local.server.authentication

import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.mapper.toEntity
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.first
import java.util.Date

fun Application.authenticationController(applicationDatabase: ApplicationDatabase) {
    val secret = "Hussanini Enterprise"
    val issuer = "http://"
    val audience = "ktor-client"
    val validityMs = 36_000_00L * 24

    val algorithm: Algorithm = Algorithm.HMAC256(secret)

    install(Authentication) {
        this.jwt("auth-jwt") {
            realm = "Protected API"
            verifier(JWT.require(algorithm).withAudience(audience).withIssuer(issuer).build())
            validate { credential ->
                val email = credential.payload.getClaim("email").asString()

                if (!email.isNullOrBlank()) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }

    fun makeToken(id: String, email: String): String {
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("id", id)
            .withClaim("email", email)
            .withExpiresAt(Date(System.currentTimeMillis() + validityMs))
            .sign(algorithm)
    }

    routing {
        route("/authentication") {
            post("/signin") {
                val request = call.receive<AuthenticationRequest>()
                val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(request.email).first()

                if (currentAuth == null) {
                    call.respond(
                        status = HttpStatusCode.Unauthorized,
                        message = AuthenticationResponse(
                            success = false,
                            message = "Email or password incorrect"
                        )
                    )
                    return@post
                }

                val isPasswordCorrect = BCrypt.verifyer().verify(
                    request.password.toCharArray(),
                    currentAuth.password
                ).verified

                if (!isPasswordCorrect) {
                    call.respond(
                        status = HttpStatusCode.Unauthorized,
                        message = AuthenticationResponse(
                            success = false,
                            message = "Email or password incorrect"
                        )
                    )
                    return@post
                }

                call.respond(
                    status = HttpStatusCode.OK,
                    message = AuthenticationResponse(true, "Authentication Successful")
                )
            }

            post("/signup") {
                val request = call.receive<AuthenticationRequest>()
                val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(request.email).first()

                if (currentAuth?.email != null) {
                    call.respond(
                        status = HttpStatusCode.Conflict,
                        message = AuthenticationResponse(
                            success = false,
                            message = "Email Already Used"
                        )
                    )
                    return@post
                }

                applicationDatabase.authenticationDao.upsert(request.toEntity())

                call.respond(
                    status = HttpStatusCode.Created,
                    message = AuthenticationResponse(true, "Account Created")
                )
            }
        }

        authenticate("auth-jwt") {
            get("/me") {
                val principal = call.principal<JWTPrincipal>()
                val email = principal?.payload?.getClaim("email")?.asString()

                call.respond(
                    status = HttpStatusCode.OK,
                    message = mapOf("email" to email)
                )
            }
        }
    }
}