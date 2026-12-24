package com.a.server.presentation.authentication.userlist

import com.a.server.domain.model.authentication.UserModel

data class UserListState(
    val isSearchTextFieldVisible: Boolean = false,
    val searchQuery: String = "",

    val isDeleteUserDialogVisible: Boolean = false,
    val userToDelete: UserModel = UserModel.createInitial(),

    val isUsersLoading: Boolean = true,
    val isUsersError: String? = null,
    val users: List<UserModel> = emptyList(),
    val filteredUsers: List<UserModel> = emptyList()
)
