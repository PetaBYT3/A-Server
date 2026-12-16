package com.a.server.presentation.authentication.userdetail

import com.a.server.domain.model.authentication.UserModel

data class UserDetailState(
    val isAuthLoading: Boolean = true,
    val isAuthError: String? = null,
    val authentication: UserModel? = null,

    val isDialogAlertDeleteAuthenticationVisible: Boolean = false
)
