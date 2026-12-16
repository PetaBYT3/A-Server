package com.a.server.presentation.authentication.userlist

import com.a.server.domain.model.authentication.UserModel

data class UserListState(
    val isSearchVisible: Boolean = false,
    val searchQuery: String = "",

    val isAuthenticationListLoading: Boolean = true,
    val isAuthenticationListError: String? = null,
    val authenticationList: List<UserModel> = emptyList(),
    val filteredAuthenticationList: List<UserModel> = emptyList(),
    val selectedAuthenticationId: Set<String> = emptySet(),

    val isDeleteDialogVisible: Boolean = false
)
