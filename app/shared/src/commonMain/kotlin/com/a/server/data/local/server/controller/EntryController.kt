package com.a.server.data.local.server.controller

import com.a.server.data.util.SystemManager
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import org.koin.core.annotation.Single

@Single
class EntryController: Controller {

    private val systemManager = SystemManager()

    override fun registerRoutes(application: Application) {
        application.routing {
            get("/") {
                call.respondText("Hello from Ktor Server running on ${systemManager.getSystemInfo()}")
            }
        }
    }

}