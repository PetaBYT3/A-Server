package com.a.server.domain.repository

import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiModel

interface DocumentationRepository {

    fun getApis(): List<ApiModel>
    fun getApi(api: Api): ApiModel

}