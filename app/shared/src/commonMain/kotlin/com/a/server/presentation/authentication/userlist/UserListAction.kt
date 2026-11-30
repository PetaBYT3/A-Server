package com.a.server.presentation.authentication.userlist

sealed interface UserListAction {
    data class Search(val newSearch: String): UserListAction
    data class Select(val newId: String): UserListAction

    data object DeleteAlertDialog: UserListAction
    data object Delete: UserListAction
}