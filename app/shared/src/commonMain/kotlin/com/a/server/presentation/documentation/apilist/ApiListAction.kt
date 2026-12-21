package com.a.server.presentation.documentation.apilist

sealed interface ApiListAction {
    data object ToggleSearchTextField: ApiListAction
    data class SearchTextField(val newQuery: String): ApiListAction
}