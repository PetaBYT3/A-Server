package com.a.server.presentation.documentation.apilist

import com.a.server.domain.model.documentation.ApiModel

data class ApiListState(
    val isSearchTextFieldVisible: Boolean = false,
    val searchQuery: String = "",

    val isApisLoading: Boolean = true,
    val isApisError: String? = null,
    val apis: List<ApiModel> = emptyList(),
    val filteredApis: List<ApiModel> = emptyList()
)
