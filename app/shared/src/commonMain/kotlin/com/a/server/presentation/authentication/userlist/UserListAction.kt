package com.a.server.presentation.authentication.userlist

sealed interface UserListAction {
    data object ToggleSearchTextField: UserListAction
    data class SearchTextField(val newQuery: String): UserListAction
}