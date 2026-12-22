package com.a.server.data.local.server.controller

import com.a.server.core.manager.SystemManager
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import org.koin.core.annotation.Single

@Single
class EntryController: Controller {

    override fun registerRoutes(application: Application) {
        application.routing {
            get("/") {
                val platformInfo = SystemManager().getInfo()
                call.respondText("Hello from Ktor Server running on $platformInfo")
            }
        }
    }

}