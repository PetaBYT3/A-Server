package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.dashboard.CallModel
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {

    fun getCalls(): Flow<Either<String, List<CallModel>>>
    fun deleteCall(ids: List<String>): Flow<Either<String, String>>

}