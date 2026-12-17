package com.a.server.presentation.dashboard.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GeneratingTokens
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.api_key
import aserver.app.shared.generated.resources.audience
import aserver.app.shared.generated.resources.host
import aserver.app.shared.generated.resources.issuer
import aserver.app.shared.generated.resources.port
import aserver.app.shared.generated.resources.secret
import aserver.app.shared.generated.resources.settings
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.filterIpInput
import com.a.server.presentation.ui.filterPortInput
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainDialog(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isInfoSettingsDialogVisible,
        icon = Icons.Rounded.Settings,
        title = stringResource(Res.string.settings),
        confirmButton = {
            onAction(MainAction.SaveInfo)
            onAction(MainAction.ToggleInfoSettingsDialog)
        },
        dismissButton = {
            onAction(MainAction.ToggleInfoSettingsDialog)
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.serverConfigurationToEdit.host,
                onValueChange = { onAction(MainAction.ServerHostTextField(filterIpInput(it))) },
                label = { Text(text = stringResource(Res.string.host)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.serverConfigurationToEdit.port.toString(),
                onValueChange = { onAction(MainAction.ServerPortTextField(filterPortInput(it))) },
                label = { Text(text = stringResource(Res.string.port)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.serverConfigurationToEdit.apiKey,
                onValueChange = { onAction(MainAction.ApiKeyTextField(it)) },
                label = { Text(text = stringResource(Res.string.api_key)) },
                trailingIcon = {
                    IconButton(
                        onClick = { onAction(MainAction.GenerateApiKey) },
                        content = { Icon(Icons.Rounded.GeneratingTokens, null) }
                    )
                },
                singleLine = true
            )
        }
    }

    SimpleAlertDialog(
        visible = state.isJwtSettingsDialogVisible,
        icon = Icons.Rounded.Settings,
        title = stringResource(Res.string.settings),
        confirmButton = {
            onAction(MainAction.SaveJwtConfiguration)
            onAction(MainAction.ShowAndDismissJwtConfigurationDialog)
        },
        dismissButton = {
            onAction(MainAction.ShowAndDismissJwtConfigurationDialog)
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.jwtConfigurationModelToUpsert.secret,
                onValueChange = { onAction(MainAction.JwtSecretTextField(it)) },
                label = { Text(text = stringResource(Res.string.secret)) }
            )
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.jwtConfigurationModelToUpsert.issuer,
                onValueChange = { onAction(MainAction.JwtIssuerTextField(it)) },
                label = { Text(text = stringResource(Res.string.issuer)) }
            )
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.jwtConfigurationModelToUpsert.audience,
                onValueChange = { onAction(MainAction.JwtAudienceTextField(it)) },
                label = { Text(text = stringResource(Res.string.audience)) }
            )
        }
    }
}