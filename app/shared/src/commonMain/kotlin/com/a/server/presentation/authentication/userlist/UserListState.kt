package com.a.server.presentation.authentication.userlist

import com.a.server.domain.model.authentication.AuthenticationModel

data class UserListState(
    val isSearchVisible: Boolean = false,
    val searchQuery: String = "",

    val isAuthenticationListLoading: Boolean = true,
    val isAuthenticationListError: String? = null,
    val authenticationList: List<AuthenticationModel> = emptyList(),
    val filteredAuthenticationList: List<AuthenticationModel> = emptyList(),
    val selectedAuthenticationId: Set<String> = emptySet(),

    val isDeleteDialogVisible: Boolean = false
)
