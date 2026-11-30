package com.a.server.presentation.dashboard.main

import com.a.server.domain.model.server.ServerModel
import com.a.server.domain.model.storage.StorageModel
import com.a.server.domain.model.tunnel.TunnelModel

data class MainState(
    val serverState: ServerModel = ServerModel(),
    val serverPort: String = "",
    val serverHost: String = "",
    val isServerLoading: Boolean = false,

    val tunnelState: TunnelModel = TunnelModel(),
    val isTunnelLoading: Boolean = false,

    val authenticationSize: Int = 0,

    val storageState: StorageModel = StorageModel(),
    val storagePath: String = ""
)
