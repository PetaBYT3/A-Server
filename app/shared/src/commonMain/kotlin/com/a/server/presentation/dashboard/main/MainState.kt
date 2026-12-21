package com.a.server.presentation.dashboard.main

import com.a.server.domain.model.authentication.JwtConfigurationModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.server.ServerConfigurationModel
import com.a.server.domain.model.server.ServerModel
import com.a.server.domain.model.storage.StorageModel
import com.a.server.domain.model.tunnel.TunnelModel

data class MainState(
    //Info Card State
    val isInfoSettingsDialogVisible: Boolean = false,
    val serverConfigurationToEdit: ServerConfigurationModel = ServerConfigurationModel(),

    val server: ServerModel = ServerModel(),
    val isServerLoading: Boolean = false,
    val serverConfiguration: ServerConfigurationModel = ServerConfigurationModel(),
    val tunnel: TunnelModel = TunnelModel(),
    val isTunnelLoading: Boolean = false,
    val isApiKeyVisible: Boolean = false,

    //Authentication Card State
    val jwtConfigurationModel: JwtConfigurationModel = JwtConfigurationModel(),
    val jwtConfigurationModelToUpsert: JwtConfigurationModel = JwtConfigurationModel(),
    val isJwtSettingsDialogVisible: Boolean = false,

    //Database Card State
    val totalTable: Int = 0,

    //Storage Card State
    val storageState: StorageModel = StorageModel(),

    val calls: List<CallModel> = emptyList()
)
