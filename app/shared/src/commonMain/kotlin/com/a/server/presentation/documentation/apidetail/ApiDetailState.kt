package com.a.server.presentation.documentation.apidetail

import com.a.server.domain.model.documentation.ApiModel

data class ApiDetailState(
    val isApiLoading: Boolean = true,
    val isApiError: String? = null,
    val api: ApiModel = ApiModel.createInitialState()
)
