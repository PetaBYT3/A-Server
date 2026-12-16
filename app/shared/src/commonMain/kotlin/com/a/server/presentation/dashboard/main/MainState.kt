package com.a.server.presentation.dashboard.main

import com.a.server.domain.model.authentication.JwtConfigurationModel
import com.a.server.domain.model.server.ServerModel
import com.a.server.domain.model.storage.StorageModel
import com.a.server.domain.model.tunnel.TunnelModel

data class MainState(
    val serverState: ServerModel = ServerModel(),
    val isServerLoading: Boolean = false,
    val isServerSettingsDialogVisible: Boolean = false,
    val serverPort: String = "",
    val serverHost: String = "",

    val tunnelState: TunnelModel = TunnelModel(),
    val isTunnelLoading: Boolean = false,

    val apiKey: String = "",
    val isGenerateApiKeyLoading: Boolean = false,

    val jwtConfigurationModel: JwtConfigurationModel = JwtConfigurationModel(),
    val jwtConfigurationModelToUpsert: JwtConfigurationModel = JwtConfigurationModel(),
    val isJwtSettingsDialogVisible: Boolean = false,

    val totalTable: Int = 0,

    val storageState: StorageModel = StorageModel()
)
