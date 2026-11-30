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
        getAuthenticationList()
    }

    private fun getAuthenticationList() {
        viewModelScope.launch {
            authenticationRepository.getList().collect { either ->
                either.onRight { authenticationModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            authenticationList = authenticationModels,
                            isAuthenticationListLoading = false
                        )
                    }
                    search(query = "")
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
            is UserListAction.Search -> {
                search(query = action.newSearch)
            }
            is UserListAction.Select -> {
                select(id = action.newId)
            }
            UserListAction.DeleteAlertDialog -> {
                _state.update { currentState ->
                    currentState.copy(isDeleteDialogVisible = !currentState.isDeleteDialogVisible)
                }
            }
            UserListAction.Delete -> {
                delete()
            }
        }
    }

    private fun search(query: String) {
        val filteredAuthenticationList = if (query.isBlank()) {
            _state.value.authenticationList
        } else {
            _state.value.authenticationList.filter { authenticationUi ->
                authenticationUi.email.contains(other = query, ignoreCase = true)
            }
        }

        _state.update { currentState ->
            currentState.copy(
                searchKey = query,
                filteredAuthenticationList = filteredAuthenticationList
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
            authenticationRepository.delete(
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