package com.a.server.presentation.dashboard.main

import io.github.vinceglb.filekit.PlatformFile

sealed interface MainAction {
    data object ToggleServer: MainAction
    data object ShowAndDismissServerSettingsDialog: MainAction
    data class PortTextField(val newPort: String): MainAction
    data class HostTextField(val newHost: String): MainAction
    data object SaveServerConfiguration: MainAction

    data object ToggleTunnel: MainAction

    data object GenerateApiKey: MainAction

    //Authentication Action
    data object ShowAndDismissJwtConfigurationDialog: MainAction
    data class JwtSecretTextField(val newSecret: String): MainAction
    data class JwtIssuerTextField(val newIssuer: String): MainAction
    data class JwtAudienceTextField(val newAudience: String): MainAction
    data object SaveJwtConfiguration: MainAction

    data class ChangeStorage(val platformFile: PlatformFile): MainAction
}