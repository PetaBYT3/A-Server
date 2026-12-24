package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.dashboard.DatabaseInfo
import com.a.server.domain.model.server.ServerModel
import com.a.server.domain.model.tunnel.TunnelModel
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {

    val serverState: Flow<ServerModel>
    fun toggleServer(): Flow<Either<String, String>>

    val tunnelState: Flow<TunnelModel>
    fun toggleTunnel(): Flow<Either<String, String>>

    fun getDatabaseInfo(): Flow<DatabaseInfo>

    fun getCalls(): Flow<Either<String, List<CallModel>>>
    fun deleteCall(ids: List<String>): Flow<Either<String, String>>

}