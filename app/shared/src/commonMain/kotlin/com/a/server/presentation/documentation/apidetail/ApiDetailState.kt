package com.a.server.presentation.documentation.apidetail

import com.a.server.domain.model.documentation.ApiModel

data class ApiDetailState(
    val api: ApiModel = ApiModel.createInitialState()
)
