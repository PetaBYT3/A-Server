package com.a.server.presentation.authentication.userdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class UserDetailViewModel(
    @InjectedParam
    private val authId: String,
    private val authenticationRepository: AuthenticationRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {
    private val _state = MutableStateFlow(UserDetailState())
    val state = _state.asStateFlow()

    init {
        getAuthentication()
    }

    fun getAuthentication() {
        viewModelScope.launch {
            authenticationRepository.getUser(
                authenticationId = authId
            ).collect { either ->
                either.onRight { authenticationModel ->
                    _state.update { currentState ->
                        currentState.copy(
                            authentication = authenticationModel,
                            isAuthLoading = false
                        )
                    }
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isAuthError = message,
                            isAuthLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: UserDetailAction) {
        when (action) {
            UserDetailAction.DialogAlertDeleteAuthentication -> {
                _state.update { currentState ->
                    currentState.copy(isDialogAlertDeleteAuthenticationVisible = !currentState.isDialogAlertDeleteAuthenticationVisible)
                }
            }
            UserDetailAction.DeleteAuthentication -> {
                deleteAuthentication()
            }
        }
    }

    private fun deleteAuthentication() {
        viewModelScope.launch {
            authenticationRepository.deleteUsers(
                ids = setOf(authId)
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.NavigateBack)
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }
}