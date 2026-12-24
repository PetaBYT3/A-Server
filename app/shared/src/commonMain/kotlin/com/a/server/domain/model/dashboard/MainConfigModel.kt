package com.a.server.domain.model.dashboard

data class MainConfigModel(
    val host: String,
    val port: String,
    val apiKey: String
) {
    companion object {
        fun createInitial(): MainConfigModel {
            return MainConfigModel(
                host = "",
                port = "",
                apiKey = ""
            )
        }
    }
}
