package com.a.server.presentation.authentication.userdetail

sealed interface UserDetailAction {
    data object ToggleDeleteUserDialog: UserDetailAction
    data object DeleteUser: UserDetailAction
}