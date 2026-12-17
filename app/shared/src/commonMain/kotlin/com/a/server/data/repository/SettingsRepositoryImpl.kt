package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.util.buildApiKey
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.domain.model.server.ServerConfigurationModel
import com.a.server.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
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

    override fun getServerConfiguration(): Flow<Either<String, ServerConfigurationModel>> {
        return flow<Either<String, ServerConfigurationModel>> {
            combine(
                settingsApi.serverHost,
                settingsApi.serverPort,
                settingsApi.apiKey
            ) { host, port, key ->
                ServerConfigurationModel(
                    host = host,
                    port = port,
                    apiKey = key
                )
            }.collect { serverConfigurationModel ->
                emit(Either.Right(serverConfigurationModel))
            }
        }.catchAndDispatch()
    }

    override fun setServerConfiguration(serverConfigurationModel: ServerConfigurationModel): Flow<Either<String, String>> {
        return flow {
            settingsApi.setServerHost(serverConfigurationModel.host)
            settingsApi.setServerPort(serverConfigurationModel.port)
            settingsApi.setApiKey(serverConfigurationModel.apiKey)
            emit(Either.Right("Configuration Saved"))
        }.catchAndDispatch()
    }

    override fun generateApiKey(): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            emit(Either.Right(buildApiKey()))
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