package com.a.server.presentation.dashboard.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.DashboardRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.util.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MainViewModel(
    private val dashboardRepository: DashboardRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state = _state.asStateFlow()

    init {
        getMainConfig()
        getMainInfo()
        getAuthenticationInfo()
        getDatabaseInfo()
        getStorageInfo()
        getCalls()
    }

    private fun getMainConfig() {
        viewModelScope.launch {
            dashboardRepository.getMainConfig().collect { mainConfigModel ->
                _state.update { currentState ->
                    currentState.copy(mainConfiguration = mainConfigModel)
                }
            }
        }
    }

    private fun getMainInfo() {
        viewModelScope.launch {
            dashboardRepository.mainInfo.collect { mainInfoModel ->
                _state.update { currentState ->
                    currentState.copy(main = mainInfoModel)
                }
            }
        }
    }

    private fun getAuthenticationInfo() {
        viewModelScope.launch {
            dashboardRepository.getAuthenticationInfo().collect { authenticationInfo ->
                _state.update { currentState ->
                    currentState.copy(
                        authenticationToUpsert = authenticationInfo,
                        authentication = authenticationInfo
                    )
                }
            }
        }
    }

    private fun getDatabaseInfo() {
        viewModelScope.launch {
            dashboardRepository.getDatabaseInfo().collect { databaseInfo ->
                _state.update { currentState ->
                    currentState.copy(database = databaseInfo)
                }
            }
        }
    }

    private fun getStorageInfo() {
        viewModelScope.launch {
            dashboardRepository.getStorageInfo().collect { storageInfo ->
                _state.update { currentState ->
                    currentState.copy(storage = storageInfo)
                }
            }
        }
    }

    private fun getCalls() {
        viewModelScope.launch {
            dashboardRepository.getCalls().collect { either ->
                either.onRight { callModels ->
                    _state.update { currentState ->
                        currentState.copy(calls = callModels)
                    }
                }
            }
        }
    }

    fun onAction(action: MainAction) {
        when (action) {
            MainAction.ToggleMainConfigDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isMainConfigDialogVisible = !currentState.isMainConfigDialogVisible
                    )
                }
            }
            is MainAction.HostTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        mainConfiguration = currentState.mainConfiguration.copy(
                            host = action.newHost
                        )
                    )
                }
            }
            is MainAction.PortTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        mainConfiguration = currentState.mainConfiguration.copy(
                            port = action.newPort
                        )
                    )
                }
            }
            is MainAction.ApiKeyTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        mainConfiguration = currentState.mainConfiguration.copy(
                            apiKey = action.newKey
                        )
                    )
                }
            }
            MainAction.GenerateApiKey -> {
                generateApiKey()
            }
            MainAction.SaveConfig -> {
                saveConfig()
            }
            MainAction.ToggleServer -> {
                toggleServer()
            }
            MainAction.ToggleTunnel -> {
                toggleTunnel()
            }
            MainAction.ToggleAuthenticationDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isAuthenticationDialogVisible = !currentState.isAuthenticationDialogVisible
                    )
                }
            }
            is MainAction.SecretTextField -> {
                secretTextField(action.newSecret)
            }
            MainAction.GenerateRandomSecret -> {
                generateRandomSecret()
            }
            is MainAction.IssuerTextField -> {
                issuerTextField(action.newIssuer)
            }
            is MainAction.AudienceTextField -> {
                audienceTextField(action.newAudience)
            }
            MainAction.UpsertAuthentication -> {
                upsertAuthentication()
            }
            MainAction.ClearCallLog -> {
                clearCallLog()
            }
            is MainAction.DeleteCallLog -> {
                deleteCallLog(action.id)
            }
            is MainAction.CopyText -> {
                copyText(action.text, action.message)
            }
        }
    }

    private fun generateApiKey() {
        viewModelScope.launch {
            _state.update { currentState ->
                currentState.copy(
                    mainConfiguration = currentState.mainConfiguration.copy(
                        apiKey = dashboardRepository.generateRandomKey()
                    )
                )
            }
        }
    }

    private fun saveConfig() {
        viewModelScope.launch {
            dashboardRepository.setMainConfig(
                mainConfigModel = _state.value.mainConfiguration
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun toggleServer() {
        viewModelScope.launch {
            dashboardRepository.toggleServer().onStart {
                _state.update { currentState ->
                    currentState.copy(isServerLoading = true)
                }
            }.onCompletion {
                _state.update { currentState ->
                    currentState.copy(isServerLoading = false)
                }
            }.collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun toggleTunnel() {
        viewModelScope.launch {
            dashboardRepository.toggleTunnel().onStart {
                _state.update { currentState ->
                    currentState.copy(isTunnelLoading = true)
                }
            }.onCompletion {
                _state.update { currentState ->
                    currentState.copy(isTunnelLoading = false)
                }
            }.collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun secretTextField(secret: String) {
        _state.update { currentState ->
            currentState.copy(
                authenticationToUpsert = currentState.authenticationToUpsert.copy(
                    secret = secret
                )
            )
        }
    }

    private fun generateRandomSecret() {
        viewModelScope.launch {
            _state.update { currentState ->
                currentState.copy(
                    authenticationToUpsert = currentState.authenticationToUpsert.copy(
                        secret = dashboardRepository.generateRandomKey()
                    )
                )
            }
        }
    }

    private fun issuerTextField(issuer: String) {
        _state.update { currentState ->
            currentState.copy(
                authenticationToUpsert = currentState.authenticationToUpsert.copy(
                    issuer = issuer
                )
            )
        }
    }

    private fun audienceTextField(audience: String) {
        _state.update { currentState ->
            currentState.copy(
                authenticationToUpsert = currentState.authenticationToUpsert.copy(
                    audience = audience
                )
            )
        }
    }

    private fun upsertAuthentication() {
        viewModelScope.launch {
            dashboardRepository.setAuthenticationConfig(
                authenticationConfig = _state.value.authenticationToUpsert
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun clearCallLog() {
        viewModelScope.launch {
            dashboardRepository.deleteCall(
                ids = _state.value.calls.map { it.id }
            ).collect()
        }
    }

    private fun deleteCallLog(id: String) {
        viewModelScope.launch {
            dashboardRepository.deleteCall(
                ids = listOf(id)
            ).collect()
        }
    }

    private fun copyText(text: String, message: String) {
        viewModelScope.launch {
            screenEffect.sendEffect(NavigationEffect.CopyText(message, text))
        }
    }

}