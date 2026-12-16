package com.a.server.presentation.dashboard.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.audience
import aserver.app.shared.generated.resources.host
import aserver.app.shared.generated.resources.issuer
import aserver.app.shared.generated.resources.port
import aserver.app.shared.generated.resources.secret
import aserver.app.shared.generated.resources.settings
import com.a.server.presentation.ui.SimpleAlertDialog
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainDialog(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isServerSettingsDialogVisible,
        icon = Icons.Rounded.Settings,
        title = stringResource(Res.string.settings),
        confirmButton = {
            onAction(MainAction.SaveServerConfiguration)
            onAction(MainAction.ShowAndDismissServerSettingsDialog)
        },
        dismissButton = {
            onAction(MainAction.ShowAndDismissServerSettingsDialog)
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.serverHost,
                onValueChange = { onAction(MainAction.HostTextField(it)) },
                label = { Text(text = stringResource(Res.string.host)) }
            )
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = state.serverPort,
                onValueChange = { onAction(MainAction.PortTextField(it)) },
                label = { Text(text = stringResource(Res.string.port)) }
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