package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.bundled.Documentation
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.repository.DocumentationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class DocumentationRepositoryImpl(
    private val documentation: Documentation
): DocumentationRepository {

    override fun getApis(): Flow<Either<String, List<ApiModel>>> {
        return flow<Either<String, List<ApiModel>>> {
            val apis = documentation.getApis()
            emit(Either.Right(apis))
        }.catchAndDispatch()
    }

    override fun getApi(api: Api): Flow<Either<String, ApiModel>> {
        return flow<Either<String, ApiModel>> {
            val api = documentation.getApis().first { apiModel ->
                apiModel.api == api
            }
            emit(Either.Right(api))
        }.catchAndDispatch()
    }

}