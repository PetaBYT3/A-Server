package com.a.server.data.local.server.plugin

import com.a.server.domain.model.dashboard.CallModel
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createRouteScopedPlugin
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ulid.ULID

class CallTelemetryConfig {
    lateinit var scope: CoroutineScope
    lateinit var upsertCall: suspend (CallModel) -> Unit
}

val CallTelemetryPlugin = createRouteScopedPlugin(
    name = "callTelemetryPlugin",
    createConfiguration = ::CallTelemetryConfig
) {
    onCallRespond { pipeLineCall ->
        val status = pipeLineCall.response.status()
        val callModel = CallModel(
            id = ULID.randomULID(),
            route = pipeLineCall.request.path(),
            method = pipeLineCall.request.httpMethod.value,
            statusCode = (status?.value ?: HttpStatusCode.NotFound.value).toString(),
            statusValue = status?.description ?: HttpStatusCode.NotFound.description
        )

        pluginConfig.scope.launch {
            pluginConfig.upsertCall(callModel)
        }
    }
}