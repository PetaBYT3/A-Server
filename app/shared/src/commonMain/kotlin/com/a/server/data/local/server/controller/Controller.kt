package com.a.server.data.local.server.controller

import io.ktor.server.application.Application

interface Controller {
    fun registerRoutes(application: Application)
}