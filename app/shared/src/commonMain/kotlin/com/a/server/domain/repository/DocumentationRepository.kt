package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiModel
import kotlinx.coroutines.flow.Flow

interface DocumentationRepository {

    fun getApis(): Flow<Either<String, List<ApiModel>>>
    fun getApi(api: Api): Flow<Either<String, ApiModel>>

}