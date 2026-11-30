package com.a.server.presentation.authentication.userdetail

import com.a.server.domain.model.authentication.AuthenticationModel

data class UserDetailState(
    val isAuthLoading: Boolean = true,
    val isAuthError: String? = null,
    val authentication: AuthenticationModel? = null,

    val isDialogAlertDeleteAuthenticationVisible: Boolean = false
)
