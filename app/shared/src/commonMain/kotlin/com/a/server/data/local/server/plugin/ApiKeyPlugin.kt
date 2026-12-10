package com.a.server.data.local.server.plugin

import com.a.server.data.local.server.response.BasicResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.request.header
import io.ktor.server.response.respond

class ApiKeyConfig {
    var headerName: String = "API-Key"
    lateinit var expectedKeyProvider: suspend () -> String
}

val apiKeyPlugin = createApplicationPlugin(
    name = "ApiPlugin",
    createConfiguration = ::ApiKeyConfig
) {
    val headerName = pluginConfig.headerName
    val expectedKeyProvider = pluginConfig.expectedKeyProvider

    onCall { pipeLineCall ->
        val incomingKey = pipeLineCall.request.header(headerName)?.trim()
            ?: pipeLineCall.request.header("Authorization")
            ?.takeIf { it.startsWith("Bearer", ignoreCase = true) }
            ?.substringAfter(" ")
            ?.trim()

        if (incomingKey.isNullOrEmpty()) {
            pipeLineCall.respond(
                status = HttpStatusCode.Unauthorized,
                message = BasicResponse(
                    success = false,
                    message = "API Key Required"
                )
            )
            return@onCall
        }

        val expectedKey = expectedKeyProvider()
        if (expectedKey != incomingKey) {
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