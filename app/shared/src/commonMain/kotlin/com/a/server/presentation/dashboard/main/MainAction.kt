package com.a.server.presentation.dashboard.main

import io.github.vinceglb.filekit.PlatformFile

sealed interface MainAction {

    //Info Card Action
    data object ToggleInfoSettingsDialog: MainAction
    data class ServerHostTextField(val newHost: String): MainAction
    data class ServerPortTextField(val newPort: String): MainAction
    data class ApiKeyTextField(val newKey: String): MainAction
    data object GenerateApiKey: MainAction
    data object SaveInfo: MainAction

    data object ToggleApiKeyVisibility: MainAction
    data object ToggleServer: MainAction
    data object ToggleTunnel: MainAction

    //Authentication Action
    data object ShowAndDismissJwtConfigurationDialog: MainAction
    data class JwtSecretTextField(val newSecret: String): MainAction
    data class JwtIssuerTextField(val newIssuer: String): MainAction
    data class JwtAudienceTextField(val newAudience: String): MainAction
    data object SaveJwtConfiguration: MainAction

    data class ChangeStorage(val platformFile: PlatformFile): MainAction

    data class CopyText(val text: String, val message: String): MainAction

    //Call Log
    data class DeleteCallLog(val id: String): MainAction

}