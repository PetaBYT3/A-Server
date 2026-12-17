package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.server.ServerConfigurationModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    fun getServerConfiguration(): Flow<Either<String, ServerConfigurationModel>>
    fun setServerConfiguration(serverConfigurationModel: ServerConfigurationModel): Flow<Either<String, String>>
    fun generateApiKey(): Flow<Either<String, String>>

    val storagePath: StateFlow<String>
    fun setStoragePath(path: String): Flow<Either<String, String>>
}