package com.a.server.data.local.server

import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.EmbeddedServer

interface ServerApi {
    fun getEngine(
        host: String,
        port: Int,
        apiKey: String
    ): EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>
}