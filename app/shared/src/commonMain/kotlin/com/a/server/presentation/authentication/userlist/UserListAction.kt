package com.a.server.presentation.authentication.userlist

sealed interface UserListAction {
    data class SearchVisibility(val visible: Boolean): UserListAction
    data class SearchTextField(val newQuery: String): UserListAction
    data class Select(val newId: String): UserListAction

    data object DeleteAlertDialog: UserListAction
    data object Delete: UserListAction
}