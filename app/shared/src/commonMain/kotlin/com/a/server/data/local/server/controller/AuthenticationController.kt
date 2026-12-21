package com.a.server.data.local.server.controller

import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.request.ChangePasswordRequest
import com.a.server.data.local.server.response.AuthenticationResponse
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.domain.repository.DashboardRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.authentication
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

@Single
class AuthenticationController(
    private val authenticationRepository: AuthenticationRepository,
    private val dashboardRepository: DashboardRepository
): Controller {

    override fun registerRoutes(application: Application) {
        application.authentication {
            jwt {
                verifier {
                    authenticationRepository.getVerifier()
                }
                validate { jwtCredential ->
                    authenticationRepository.getValidator(jwtCredential)
                }
            }
        }

        application.routing {
            route("/authentication") {
                authenticate {
                    get("/current") {
                        val principal = call.principal<JWTPrincipal>()

                        authenticationRepository.getClaim(
                            jwtPrincipal = principal
                        ).first().onRight { currentModel ->
                            call.respond(
                                status = HttpStatusCode.OK,
                                message = CurrentResponse(
                                    success = true,
                                    message = "Authorized",
                                    id = currentModel.id,
                                    email = currentModel.email
                                )
                            )
                        }.onLeft { message ->
                            call.respond(
                                status = HttpStatusCode.OK,
                                message = CurrentResponse(
                                    success = false,
                                    message = message,
                                    id = null,
                                    email = null
                                )
                            )
                        }
                    }
                }

                post("/sign-in") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signIn(
                        email = request.email,
                        password = request.password
                    ).first().onRight { authResult ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = AuthenticationResponse(
                                success = true,
                                message = authResult.message,
                                token = authResult.token
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Unauthorized,
                            message = AuthenticationResponse(
                                success = false,
                                message = message,
                                token = null
                            )
                        )
                    }
                }

                post("/sign-up") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signUp(
                        email = request.email,
                        password = request.password
                    ).first().onRight { authResult ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = AuthenticationResponse(
                                success = true,
                                message = authResult.message,
                                token = authResult.token
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Conflict,
                            message = AuthenticationResponse(
                                success = false,
                                message = message,
                                token = null
                            )
                        )
                    }
                }

                post("/change-password") {
                    val request = call.receive<ChangePasswordRequest>()

                    authenticationRepository.changePassword(
                        email = request.email,
                        oldPassword = request.oldPassword,
                        newPassword = request.newPassword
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

                post("/signout") {

                }
            }
        }
    }

}