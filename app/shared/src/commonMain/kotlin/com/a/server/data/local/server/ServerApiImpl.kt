package com.a.server.data.local.server

import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.server.controller.AuthenticationController
import com.a.server.data.local.server.controller.DatabaseController
import com.a.server.data.local.server.controller.EntryController
import com.a.server.data.local.server.controller.StorageController
import com.a.server.data.local.server.plugin.ApiKeyPlugin
import com.a.server.data.local.server.plugin.CallTelemetryPlugin
import com.a.server.data.mapper.toEntity
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

@Single
class ServerApiImpl(
    private val applicationDatabase: ApplicationDatabase,
    private val entryController: EntryController,
    private val authenticationController: AuthenticationController,
    private val databaseController: DatabaseController,
    private val storageController: StorageController
): ServerApi {

    override fun getEngine(
        host: String,
        port: Int,
        apiKey: String
    ): EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration> {
        return embeddedServer(CIO, port, host) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }

            install(CallTelemetryPlugin) {
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                upsertCall = { applicationDatabase.callDao.upsertCall(it.toEntity()) }
            }

            install(ApiKeyPlugin) {
                expectedKey = apiKey
            }

            entryController.registerRoutes(this)
            authenticationController.registerRoutes(this)
            databaseController.registerRoutes(this)
            storageController.registerRoutes(this)
        }
    }

}