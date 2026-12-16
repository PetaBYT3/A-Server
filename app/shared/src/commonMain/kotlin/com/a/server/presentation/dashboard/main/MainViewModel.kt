package com.a.server.presentation.dashboard.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.AuthenticationRepository
import com.a.server.domain.repository.DatabaseRepository
import com.a.server.domain.repository.ServerRepository
import com.a.server.domain.repository.SettingsRepository
import com.a.server.domain.repository.StorageRepository
import com.a.server.domain.repository.TunnelRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.ScreenEffect
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.absolutePath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state = _state.asStateFlow()

    init {
        getServerHost()
        getServerPort()
        getServerState()
        getTunnelState()
        getApiKey()
        getJwtConfiguration()
        getTotalTable()
        getStorageState()
    }

    private fun getServerHost() {
        viewModelScope.launch {
            settingsRepository.serverPort.collect { port ->
                _state.update { currentState ->
                    currentState.copy(serverPort = port.toString())
                }
            }
        }
    }

    private fun getServerPort() {
        viewModelScope.launch {
            settingsRepository.serverHost.collect { host ->
                _state.update { currentState ->
                    currentState.copy(serverHost = host)
                }
            }
        }
    }

    private fun getServerState() {
        viewModelScope.launch {
            serverRepository.serverState.collect { serverModel ->
                _state.update { currentState ->
                    currentState.copy(serverState = serverModel)
                }
            }
        }
    }

    private fun getTunnelState() {
        viewModelScope.launch {
            tunnelRepository.tunnelState.collect { tunnelModel ->
                _state.update { currentState ->
                    currentState.copy(tunnelState = tunnelModel)
                }
            }
        }
    }

    private fun getApiKey() {
        viewModelScope.launch {
            settingsRepository.apiKey.collect { apiKey ->
                _state.update { currentState ->
                    currentState.copy(apiKey = apiKey)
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

    fun onAction(action: MainAction) {
        when (action) {
            MainAction.ToggleServer -> {
                toggleServer()
            }
            MainAction.ShowAndDismissServerSettingsDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isServerSettingsDialogVisible = !currentState.isServerSettingsDialogVisible
                    )
                }
            }
            is MainAction.PortTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        serverPort = action.newPort
                    )
                }
            }
            is MainAction.HostTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        serverHost = action.newHost
                    )
                }
            }
            MainAction.SaveServerConfiguration -> {
                saveServerConfiguration()
            }
            MainAction.ToggleTunnel -> {
                toggleTunnel()
            }
            MainAction.GenerateApiKey -> {
                generateApiKey()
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

    private fun saveServerConfiguration() {
        viewModelScope.launch {
            settingsRepository.setServerPortAndHost(
                port = _state.value.serverPort.toInt(),
                host = _state.value.serverHost
            ).collect { either ->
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

    private fun generateApiKey() {
        viewModelScope.launch {
            settingsRepository.generateApiKey().onStart {
                _state.update { currentState ->
                    currentState.copy(isGenerateApiKeyLoading = true)
                }
            }.onCompletion {
                _state.update { currentState ->
                    currentState.copy(isGenerateApiKeyLoading = false)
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

}