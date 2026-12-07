package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.util.buildApiKey
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import org.koin.core.annotation.Single

@Single
class SettingsRepositoryImpl(
    private val settingsApi: SettingsApi
): SettingsRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        checkCurrentApiKey()
    }

    override val serverPort: StateFlow<Int> = settingsApi.serverPort
    override val serverHost: StateFlow<String> = settingsApi.serverHost

    override fun setServerPortAndHost(
        port: Int,
        host: String
    ): Flow<Either<String, String>> {
        return flow {
            settingsApi.setServerPort(port)
            settingsApi.setServerHost(host)
            emit(Either.Right("Server Configuration Saved"))
        }.catchAndDispatch()
    }

    override val apiKey: Flow<String> = settingsApi.apiKey

    override fun generateApiKey(): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            val newApiKey = buildApiKey()
            settingsApi.setApiKey(newApiKey)

            emit(Either.Right("New API Key Generated"))
        }.catchAndDispatch()
    }

    override val storagePath: StateFlow<String> = settingsApi.storagePath

    override fun setStoragePath(path: String): Flow<Either<String, String>> {
        return flow {
            settingsApi.setStoragePath(path)
            emit(Either.Right("Storage Path Saved"))
        }.catchAndDispatch()
    }

    private fun checkCurrentApiKey() {
        repositoryScope.launch {
            if (settingsApi.apiKey.first().isBlank()) {
                generateApiKey().collect()
            }
        }
    }

}