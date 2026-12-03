package com.a.server.data.local.server.controller

import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.domain.repository.AuthenticationRepository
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
import org.koin.core.annotation.Single
import java.util.Date

@Single
class AuthenticationController(
    private val authenticationRepository: AuthenticationRepository
): Controller {

    override fun registerRoutes(application: Application) {
        val secret = "Hussanini Enterprise"
        val issuer = "http://"
        val audience = "ktor-client"
        val validityMs = 36_000_00L * 24

        val algorithm: Algorithm = Algorithm.HMAC256(secret)

        application.install(Authentication) {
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

        application.routing {
            route("/authentication") {
                post("/signin") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signIn(
                        email = request.email,
                        password = request.password
                    ).first().onRight { message ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = BasicResponse(
                                success = true,
                                message = message
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Unauthorized,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
                }

                post("/signup") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signUp(
                        email = request.email,
                        password = request.password
                    ).first().onRight { message ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = BasicResponse(
                                success = true,
                                message = message
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Conflict,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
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

}