package com.a.server.presentation.dashboard.main

import com.a.server.domain.model.dashboard.AuthenticationInfoModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.dashboard.DatabaseInfoModel
import com.a.server.domain.model.dashboard.MainConfigModel
import com.a.server.domain.model.dashboard.MainInfoModel
import com.a.server.domain.model.dashboard.StorageInfoModel

data class MainState(
    //Info Card State
    val isMainConfigDialogVisible: Boolean = false,
    val mainConfiguration: MainConfigModel = MainConfigModel.createInitial(),

    val main: MainInfoModel = MainInfoModel.createInitial(),
    val isServerLoading: Boolean = false,
    val isTunnelLoading: Boolean = false,

    //Authentication Card State
    val isAuthenticationDialogVisible: Boolean = false,
    val authenticationToUpsert: AuthenticationInfoModel = AuthenticationInfoModel.createInitial(),
    val authentication: AuthenticationInfoModel = AuthenticationInfoModel.createInitial(),

    //Database Card State
    val database: DatabaseInfoModel = DatabaseInfoModel.createInitial(),

    //Storage Card State
    val storage: StorageInfoModel = StorageInfoModel.createInitial(),

    //Api Call State
    val calls: List<CallModel> = emptyList()
)
