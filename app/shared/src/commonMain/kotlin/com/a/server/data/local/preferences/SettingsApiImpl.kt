@file:OptIn(ExperimentalSettingsApi::class)

package com.a.server.data.local.preferences

import com.a.server.data.local.platform.DirectoryApi
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getIntStateFlow
import com.russhwolf.settings.coroutines.getStringStateFlow
import com.russhwolf.settings.set
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Single

@Single
class SettingsApiImpl(
    private val observableSettings: ObservableSettings,
    private val directoryApi: DirectoryApi
): SettingsApi {

    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private companion object {
        const val SERVER_PORT = "server_port"
        const val SERVER_HOST = "server_host"
        const val API_KEY = "api_key"
        const val JWT_SECRET = "jwt_secret"
        const val JWT_ISSUER = "jwt_issuer"
        const val JWT_AUDIENCE = "jwt_audience"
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
        defaultValue = ""
    )

    override suspend fun setApiKey(apiKey: String) {
        observableSettings.set(
            key = API_KEY,
            value = apiKey
        )
    }

    override val jwtSecret: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = JWT_SECRET,
        defaultValue = "",
    )

    override suspend fun setJwtSecret(secret: String) {
        observableSettings.set(
            key = JWT_SECRET,
            value = secret
        )
    }

    override val jwtIssuer: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = JWT_ISSUER,
        defaultValue = ""
    )

    override suspend fun setJwtIssuer(issuer: String) {
        observableSettings.set(
            key = JWT_ISSUER,
            value = issuer
        )
    }

    override val jwtAudience: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = JWT_AUDIENCE,
        defaultValue = ""
    )

    override suspend fun setJwtAudience(audience: String) {
        observableSettings.set(
            key = JWT_AUDIENCE,
            value = audience
        )
    }

    override val storagePath: StateFlow<String> = observableSettings.getStringStateFlow(
        coroutineScope = settingsScope,
        key = STORAGE_PATH,
        defaultValue = directoryApi.getStoragePath()
    )

    override suspend fun setStoragePath(path: String) {
        observableSettings.set(
            key = STORAGE_PATH,
            value = path
        )
    }

}