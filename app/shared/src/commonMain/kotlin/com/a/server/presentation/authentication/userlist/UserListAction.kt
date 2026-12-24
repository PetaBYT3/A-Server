package com.a.server.presentation.authentication.userlist

import com.a.server.domain.model.authentication.UserModel

sealed interface UserListAction {
    data object ToggleSearchTextField: UserListAction
    data class SearchTextField(val newQuery: String): UserListAction

    data class ToggleDeleteUserDialog(val userToDelete: UserModel? = null): UserListAction
    data object DeleteUser: UserListAction
}