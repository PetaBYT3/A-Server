@file:OptIn(ExperimentalSettingsApi::class)

package com.a.server.data.local.preferences

import com.a.server.data.local.file.FileApi
import com.a.server.data.mapper.toHex
import com.a.server.data.util.generateRandomSecureBytes
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getIntStateFlow
import com.russhwolf.settings.coroutines.getStringStateFlow
import com.russhwolf.settings.set
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Single

@Single
class SettingsApiImpl(
    private val observableSettings: ObservableSettings,
    private val fileApi: FileApi
): SettingsApi {

    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private companion object {
        const val SERVER_PORT = "server_port"
        const val SERVER_HOST = "server_host"
        const val API_KEY = "api_key"
        const val SECRET = "jwt_secret"
        const val ISSUER = "jwt_issuer"
        const val AUDIENCE = "jwt_audience"
        const val DATABASE_OPERATION = "database_operation"
        const val STORAGE_PATH = "storage_path"
    }

    override val serverPort: StateFlow<Int> = observableSettings.getIntStateFlow(
        coroutineScope = settingsScope,
        key = SERVER_PORT,
        defaultValue = 8080
    )

    override suspend fun setServerPort(port: Int) {
        observableSettings.set(
            key = SERVER_PORT,
            value = port
        )
    }

    override val serverHost: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = SERVER_HOST,
        defaultValue = "0.0.0.0"
    )

    override suspend fun setServerHost(host: String) {
        observableSettings.set(
            key = SERVER_HOST,
            value = host
        )
    }

    override val apiKey: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = API_KEY,
        defaultValue = generateRandomSecureBytes().toHex()
    )

    override suspend fun setApiKey(apiKey: String) {
        observableSettings.set(
            key = API_KEY,
            value = apiKey
        )
    }

    override val secret: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = SECRET,
        defaultValue = generateRandomSecureBytes().toHex(),
    )

    override suspend fun setSecret(secret: String) {
        observableSettings.set(
            key = SECRET,
            value = secret
        )
    }

    override val issuer: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = ISSUER,
        defaultValue = "A Server"
    )

    override suspend fun setIssuer(issuer: String) {
        observableSettings.set(
            key = ISSUER,
            value = issuer
        )
    }

    override val audience: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = AUDIENCE,
        defaultValue = "A Client"
    )

    override suspend fun setAudience(audience: String) {
        observableSettings.set(
            key = AUDIENCE,
            value = audience
        )
    }

    override val databaseOperation: Flow<Int> = observableSettings.getIntStateFlow(
        coroutineScope = settingsScope,
        key = DATABASE_OPERATION,
        defaultValue = 0
    )

    override suspend fun setDatabaseOperation(process: Int) {
        observableSettings.set(
            key = DATABASE_OPERATION,
            value = process
        )
    }

    override val storagePath: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = STORAGE_PATH,
        defaultValue = fileApi.getStoragePath()
    )

    override suspend fun setStoragePath(path: String) {
        observableSettings.set(
            key = STORAGE_PATH,
            value = path
        )
    }

}