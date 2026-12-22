package com.a.server.data.local.server.plugin

import com.a.server.data.local.server.response.BasicResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.request.header
import io.ktor.server.request.path
import io.ktor.server.response.respond

class ApiKeyConfig {
    var headerName: String = "X-API-Key"
    lateinit var expectedKey: String
}

val ApiKeyPlugin = createApplicationPlugin(
    name = "ApiPlugin",
    createConfiguration = ::ApiKeyConfig
) {
    val headerName = pluginConfig.headerName

    onCall { pipeLineCall ->
        if (pipeLineCall.request.path() == "/") {
            return@onCall
        }

        val incomingKey = pipeLineCall.request.header(headerName)?.trim()
        if (incomingKey.isNullOrEmpty()) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = ""
            )
            return@onCall
        }

        if (pluginConfig.expectedKey != incomingKey) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = BasicResponse(
                    success = false,
                    message = "Invalid API Key"
                )
            )
            return@onCall
        }
    }
}