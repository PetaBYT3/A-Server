package com.a.server.presentation.dashboard.main

sealed interface MainAction {

    //Info Card Action
    data object ToggleMainConfigDialog: MainAction
    data class HostTextField(val newHost: String): MainAction
    data class PortTextField(val newPort: String): MainAction
    data class ApiKeyTextField(val newKey: String): MainAction
    data object GenerateApiKey: MainAction
    data object SaveConfig: MainAction

    data object ToggleServer: MainAction
    data object ToggleTunnel: MainAction

    //Authentication
    data object ToggleAuthenticationDialog: MainAction
    data class SecretTextField(val newSecret: String): MainAction
    data object GenerateRandomSecret: MainAction
    data class IssuerTextField(val newIssuer: String): MainAction
    data class AudienceTextField(val newAudience: String): MainAction
    data object UpsertAuthentication: MainAction

    //Api Call Log
    data object ClearCallLog: MainAction
    data class DeleteCallLog(val id: String): MainAction

    data class CopyText(val text: String, val message: String): MainAction

}