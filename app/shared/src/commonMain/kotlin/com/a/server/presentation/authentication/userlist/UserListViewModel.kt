package com.a.server.presentation.authentication.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.authentication.UserModel
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.util.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class UserListViewModel(
    private val authenticationRepository: AuthenticationRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val _state = MutableStateFlow(UserListState())
    val state = _state.asStateFlow()

    init {
        getUsers()
    }

    private fun getUsers() {
        viewModelScope.launch {
            authenticationRepository.getUsers().collect { either ->
                either.onRight { authenticationModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            users = authenticationModels,
                            isUsersLoading = false
                        )
                    }
                    searchTextField("")
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isUsersError = message,
                            isUsersLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: UserListAction) {
        when (action) {
            is UserListAction.ToggleSearchTextField -> {
                toggleSearchTextField()
            }
            is UserListAction.SearchTextField -> {
                searchTextField(action.newQuery)
            }
            is UserListAction.ToggleDeleteUserDialog -> {
                toggleDeleteUserDialog(action.userToDelete)
            }
            UserListAction.DeleteUser -> {
                deleteUser()
            }
        }
    }

    private fun toggleSearchTextField() {
        _state.update { currentState ->
            searchTextField("")
            currentState.copy(
                isSearchTextFieldVisible = !currentState.isSearchTextFieldVisible
            )
        }
    }

    private fun searchTextField(newQuery: String) {
        _state.update { currentState ->
            currentState.copy(
                searchQuery = newQuery,
                filteredUsers = if (newQuery.isBlank()) {
                    currentState.users
                } else {
                    currentState.users.filter { authenticationModel ->
                        authenticationModel.email.contains(newQuery, true)
                    }
                }
            )
        }
    }

    private fun toggleDeleteUserDialog(user: UserModel?) {
        _state.update { currentState ->
            currentState.copy(
                userToDelete = user ?: currentState.userToDelete,
                isDeleteUserDialogVisible = !currentState.isDeleteUserDialogVisible
            )
        }
    }

    private fun deleteUser() {
        viewModelScope.launch {
            authenticationRepository.deleteUsers(
                ids = setOf(_state.value.userToDelete.id)
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

}