package com.a.server.data.local.preferences

import kotlinx.coroutines.flow.StateFlow

interface SettingsApi {
    val serverPort: StateFlow<Int>
    suspend fun setServerPort(port: Int)

    val serverHost: StateFlow<String>
    suspend fun setServerHost(host: String)

    val apiKey: StateFlow<String>
    suspend fun setApiKey(apiKey: String)

    val storagePath: StateFlow<String>
    suspend fun setStoragePath(path: String)
}