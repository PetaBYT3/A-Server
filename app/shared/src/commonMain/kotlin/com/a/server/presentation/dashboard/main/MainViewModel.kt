package com.a.server.presentation.dashboard.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.core.manager.SystemManager
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.domain.repository.DashboardRepository
import com.a.server.domain.repository.DatabaseRepository
import com.a.server.domain.repository.ServerRepository
import com.a.server.domain.repository.SettingsRepository
import com.a.server.domain.repository.StorageRepository
import com.a.server.domain.repository.TunnelRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.navigation.NavigationEffect.ShowSnackBar
import com.a.server.presentation.ScreenEffect
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.absolutePath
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
    private val settingsRepository: SettingsRepository,
    private val serverRepository: ServerRepository,
    private val tunnelRepository: TunnelRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val databaseRepository: DatabaseRepository,
    private val storageRepository: StorageRepository,
    private val dashboardRepository: DashboardRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val systemManager = SystemManager()

    private val _state = MutableStateFlow(MainState())
    val state = _state.asStateFlow()

    init {
        getServerConfiguration()
        getServerState()
        getTunnelState()
        getJwtConfiguration()
        getTotalTable()
        getStorageState()
        getCalls()
    }

    private fun getServerConfiguration() {
        viewModelScope.launch {
            settingsRepository.getServerConfiguration().collect { either ->
                either.onRight { serverConfigurationModel ->
                    _state.update { currentState ->
                        currentState.copy(
                            serverConfiguration = serverConfigurationModel,
                            serverConfigurationToEdit = serverConfigurationModel
                        )
                    }
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun getServerState() {
        viewModelScope.launch {
            serverRepository.serverState.collect { serverModel ->
                _state.update { currentState ->
                    currentState.copy(server = serverModel)
                }
            }
        }
    }

    private fun getTunnelState() {
        viewModelScope.launch {
            tunnelRepository.tunnelState.collect { tunnelModel ->
                _state.update { currentState ->
                    currentState.copy(tunnel = tunnelModel)
                }
            }
        }
    }

    private fun getJwtConfiguration() {
        viewModelScope.launch {
            authenticationRepository.getJwtConfiguration().collect { either ->
                either.onRight { jwtConfiguration ->
                    _state.update { currentState ->
                        currentState.copy(
                            jwtConfigurationModel = jwtConfiguration,
                            jwtConfigurationModelToUpsert = jwtConfiguration
                        )
                    }
                }
            }
        }
    }

    private fun getTotalTable() {
        viewModelScope.launch {
            databaseRepository.getTables().collect { either ->
                either.onRight { tableWithFieldsModels ->
                    _state.update { currentState ->
                        currentState.copy(totalTable = tableWithFieldsModels.size)
                    }
                }
            }
        }
    }

    private fun getStorageState() {
        viewModelScope.launch {
            storageRepository.storageState.collect { storageModel ->
                _state.update { currentState ->
                    currentState.copy(storageState = storageModel)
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
            MainAction.ToggleInfoSettingsDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isInfoSettingsDialogVisible = !currentState.isInfoSettingsDialogVisible
                    )
                }
            }
            is MainAction.ServerHostTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        serverConfigurationToEdit = currentState.serverConfigurationToEdit.copy(
                            host = action.newHost
                        )
                    )
                }
            }
            is MainAction.ServerPortTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        serverConfigurationToEdit = currentState.serverConfigurationToEdit.copy(
                            port = action.newPort.toInt()
                        )
                    )
                }
            }
            is MainAction.ApiKeyTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        serverConfigurationToEdit = currentState.serverConfigurationToEdit.copy(
                            host = action.newKey
                        )
                    )
                }
            }
            MainAction.GenerateApiKey -> {
                generateApiKey()
            }
            MainAction.SaveInfo -> {
                saveInfo()
            }
            MainAction.ToggleApiKeyVisibility -> {
                _state.update { currentState ->
                    currentState.copy(
                        isApiKeyVisible = !currentState.isApiKeyVisible
                    )
                }
            }
            MainAction.ToggleServer -> {
                toggleServer()
            }
            MainAction.ToggleTunnel -> {
                toggleTunnel()
            }
            is MainAction.ChangeStorage -> {
                changeStorage(action.platformFile)
            }

            MainAction.ShowAndDismissJwtConfigurationDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isJwtSettingsDialogVisible = !currentState.isJwtSettingsDialogVisible
                    )
                }
            }
            is MainAction.JwtSecretTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        jwtConfigurationModelToUpsert = currentState.jwtConfigurationModelToUpsert.copy(
                            secret = action.newSecret
                        )
                    )
                }
            }
            is MainAction.JwtIssuerTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        jwtConfigurationModelToUpsert = currentState.jwtConfigurationModelToUpsert.copy(
                            issuer = action.newIssuer
                        )
                    )
                }
            }
            is MainAction.JwtAudienceTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        jwtConfigurationModelToUpsert = currentState.jwtConfigurationModelToUpsert.copy(
                            audience = action.newAudience
                        )
                    )
                }
            }
            MainAction.SaveJwtConfiguration -> {
                saveJwtConfiguration()
            }

            is MainAction.CopyText -> {
                viewModelScope.launch {
                    systemManager.copyText(action.text)
                    screenEffect.sendEffect(ShowSnackBar(action.message))
                }
            }

            is MainAction.DeleteCallLog -> {
                deleteCallLog(action.id)
            }
        }
    }

    private fun generateApiKey() {
        viewModelScope.launch {
            settingsRepository.generateApiKey().collect { either ->
                either.onRight { apiKey ->
                    _state.update { currentState ->
                        currentState.copy(
                            serverConfigurationToEdit = currentState.serverConfigurationToEdit.copy(
                                apiKey = apiKey
                            )
                        )
                    }
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun saveInfo() {
        viewModelScope.launch {
            settingsRepository.setServerConfiguration(
                serverConfigurationModel = _state.value.serverConfigurationToEdit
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
            serverRepository.toggle().onStart {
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
            tunnelRepository.toggle().onStart {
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

    private fun changeStorage(platformFile: PlatformFile) {
        viewModelScope.launch {
            settingsRepository.setStoragePath(
                path = platformFile.absolutePath()
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun saveJwtConfiguration() {
        viewModelScope.launch {
            authenticationRepository.upsertJwtConfiguration(
                jwtConfigurationModel = _state.value.jwtConfigurationModelToUpsert
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun deleteCallLog(id: String) {
        viewModelScope.launch {
            dashboardRepository.deleteCall(
                ids = listOf(id)
            ).collect()
        }
    }

}