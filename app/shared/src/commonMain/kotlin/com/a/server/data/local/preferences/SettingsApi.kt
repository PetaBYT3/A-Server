package com.a.server.data.local.preferences

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SettingsApi {

    val serverPort: StateFlow<Int>
    suspend fun setServerPort(port: Int)

    val serverHost: StateFlow<String>
    suspend fun setServerHost(host: String)

    val apiKey: StateFlow<String>
    suspend fun setApiKey(apiKey: String)

    val secret: StateFlow<String>
    suspend fun setSecret(secret: String)

    val issuer: StateFlow<String>
    suspend fun setIssuer(issuer: String)

    val audience: StateFlow<String>
    suspend fun setAudience(audience: String)

    val databaseOperation: Flow<Int>
    suspend fun setDatabaseOperation(process: Int)

    val storagePath: StateFlow<String>
    suspend fun setStoragePath(path: String)

}