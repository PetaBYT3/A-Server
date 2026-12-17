package com.a.server.domain.model.server

data class ServerConfigurationModel(
    val host: String = "",
    val port: Int = 0,
    val apiKey: String = ""
)
