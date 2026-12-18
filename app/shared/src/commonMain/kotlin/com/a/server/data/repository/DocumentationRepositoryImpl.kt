package com.a.server.data.repository

import com.a.server.data.bundled.documentationData
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.repository.DocumentationRepository
import org.koin.core.annotation.Single

@Single
class DocumentationRepositoryImpl: DocumentationRepository {

    private val apis = documentationData

    override fun getApis(): List<ApiModel> {
        return apis
    }

    override fun getApi(api: Api): ApiModel {
        return apis.first { apiModel ->
            apiModel.api == api
        }
    }

}