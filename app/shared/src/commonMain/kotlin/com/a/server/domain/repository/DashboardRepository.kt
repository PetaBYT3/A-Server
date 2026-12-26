package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.dashboard.AuthenticationInfoModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.dashboard.DatabaseInfoModel
import com.a.server.domain.model.dashboard.MainConfigModel
import com.a.server.domain.model.dashboard.MainInfoModel
import com.a.server.domain.model.dashboard.StorageInfoModel
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {

    val mainInfo: Flow<MainInfoModel>
    fun toggleServer(): Flow<Either<String, String>>
    fun toggleTunnel(): Flow<Either<String, String>>
    fun getMainConfig(): Flow<MainConfigModel>
    fun setMainConfig(mainConfigModel: MainConfigModel): Flow<Either<String, String>>

    fun getAuthenticationInfo(): Flow<AuthenticationInfoModel>
    fun setAuthenticationConfig(authenticationConfig: AuthenticationInfoModel): Flow<Either<String, String>>
    fun getDatabaseInfo(): Flow<DatabaseInfoModel>
    fun getStorageInfo(): Flow<StorageInfoModel>

    suspend fun generateRandomKey(): String

    fun getCalls(): Flow<Either<String, List<CallModel>>>
    fun deleteCall(ids: List<String>): Flow<Either<String, String>>

}