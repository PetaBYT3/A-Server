package com.a.server.data.local.server.controller

import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.request.ChangePasswordRequest
import com.a.server.data.local.server.response.AuthResponse
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.domain.repository.AuthenticationRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Single

@Single
class AuthenticationController(
    private val authenticationRepository: AuthenticationRepository
): Controller {

    override fun registerRoutes(application: Application) {
        application.routing {
            route("/authentication") {
                post("/signin") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signIn(
                        email = request.email,
                        password = request.password
                    ).first().onRight { authResult ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = AuthResponse(
                                success = true,
                                message = authResult.message,
                                sessionToken = authResult.token
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Unauthorized,
                            message = AuthResponse(
                                success = false,
                                message = message,
                                sessionToken = ""
                            )
                        )
                    }
                }

                post("/signup") {
                    val request = call.receive<AuthenticationRequest>()

                    authenticationRepository.signUp(
                        email = request.email,
                        password = request.password
                    ).first().onRight { authResult ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = AuthResponse(
                                success = true,
                                message = authResult.message,
                                sessionToken = authResult.token
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.Conflict,
                            message = AuthResponse(
                                success = false,
                                message = message,
                                sessionToken = ""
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