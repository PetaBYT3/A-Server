package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class DashboardRepository(
    private val applicationDatabase: ApplicationDatabase
): DashboardRepository {

    override fun getCalls(): Flow<Either<String, List<CallModel>>> {
        return flow<Either<String, List<CallModel>>> {
            applicationDatabase.callDao.getCalls().collect { callEntities ->
                val callModel = callEntities.map { callEntity ->
                    callEntity.toModel()
                }
                emit(Either.Right(callModel))
            }
        }.catchAndDispatch()
    }

    override fun deleteCall(ids: List<String>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            applicationDatabase.callDao.deleteCall(
                ids = ids
            )
            emit(Either.Right("Call log deleted"))
        }.catchAndDispatch()
    }

}