package com.a.server.presentation.authentication.userdetail

sealed interface UserDetailAction {
    data object DialogAlertDeleteAuthentication: UserDetailAction
    data object DeleteAuthentication: UserDetailAction
}