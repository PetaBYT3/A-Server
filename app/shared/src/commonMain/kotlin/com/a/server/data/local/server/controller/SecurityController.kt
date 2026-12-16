package com.a.server.data.local.server.controller

import com.a.server.data.local.jwt.JwtApi
import io.ktor.server.application.Application
import io.ktor.server.auth.authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import org.koin.core.annotation.Single

@Single
class SecurityController(
    val jwtApi: JwtApi
): Controller {

    override fun registerRoutes(application: Application) {
        application.authentication {
            jwt {
                verifier(jwtApi.verifier)
                validate { jwtCredential ->
                    
                }
            }
        }

        application.routing {
            post("authentication/authenticate") {

            }
        }
    }

}