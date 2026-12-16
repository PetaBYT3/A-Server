package com.a.server.presentation.authentication.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class UserListViewModel(
    private val authenticationRepository: AuthenticationRepository,
    private val screenEffect: ScreenEffect,
): ViewModel() {

    private val _state = MutableStateFlow(UserListState())
    val state = _state.asStateFlow()

    init {
        getUserList()
    }

    private fun getUserList() {
        viewModelScope.launch {
            authenticationRepository.getUsers().collect { either ->
                either.onRight { authenticationModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            authenticationList = authenticationModels,
                            isAuthenticationListLoading = false
                        )
                    }
                    searchTextField("")
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isAuthenticationListError = message,
                            isAuthenticationListLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: UserListAction) {
        when (action) {
            is UserListAction.SearchVisibility -> {
                _state.update { currentState ->
                    if (action.visible) {
                        currentState.copy(
                            isSearchVisible = true
                        )
                    } else {
                        searchTextField("")
                        currentState.copy(
                            isSearchVisible = false
                        )
                    }
                }
            }
            is UserListAction.SearchTextField -> {
                searchTextField(action.newQuery)
            }
            is UserListAction.Select -> {
                select(action.newId)
            }
            UserListAction.DeleteAlertDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isDeleteDialogVisible = !currentState.isDeleteDialogVisible
                    )
                }
            }
            UserListAction.Delete -> {
                delete()
            }
        }
    }

    private fun searchTextField(newQuery: String) {
        _state.update { currentState ->
            currentState.copy(
                searchQuery = newQuery,
                filteredAuthenticationList = if (newQuery.isBlank()) {
                    currentState.authenticationList
                } else {
                    currentState.authenticationList.filter { authenticationModel ->
                        authenticationModel.email.contains(other = newQuery, ignoreCase = true)
                    }
                }
            )
        }
    }

    private fun select(id: String) {
        val isAlreadySelected = id in _state.value.selectedAuthenticationId

        _state.update { currentState ->
            currentState.copy(
                selectedAuthenticationId = if (isAlreadySelected) {
                    currentState.selectedAuthenticationId - id
                } else {
                    currentState.selectedAuthenticationId + id
                }
            )
        }
    }

    private fun delete() {
        viewModelScope.launch {
            authenticationRepository.deleteUsers(
                ids = _state.value.selectedAuthenticationId
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                    _state.update { currentState ->
                        currentState.copy(
                            selectedAuthenticationId = emptySet()
                        )
                    }
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

}