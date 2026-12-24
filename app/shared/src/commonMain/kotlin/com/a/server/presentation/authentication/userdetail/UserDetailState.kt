package com.a.server.presentation.authentication.userdetail

import com.a.server.domain.model.authentication.UserModel

data class UserDetailState(
    val isDeleteUserDialogVisible: Boolean = false,

    val isUserLoading: Boolean = true,
    val isUserError: String? = null,
    val user: UserModel? = null
)
