package com.a.server.presentation.documentation.apilist

import com.a.server.domain.model.documentation.ApiModel

data class ApiListState(
    val apis: List<ApiModel> = emptyList()
)
