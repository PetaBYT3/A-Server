package com.a.server.presentation.dashboard.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.api_key
import aserver.app.shared.generated.resources.host_24px
import aserver.app.shared.generated.resources.info
import aserver.app.shared.generated.resources.local_base_url
import aserver.app.shared.generated.resources.not_available
import aserver.app.shared.generated.resources.offline
import aserver.app.shared.generated.resources.online
import aserver.app.shared.generated.resources.remote_base_url
import aserver.app.shared.generated.resources.start_server
import aserver.app.shared.generated.resources.start_tunnel
import aserver.app.shared.generated.resources.stop_server
import aserver.app.shared.generated.resources.stop_tunnel
import com.a.server.core.util.toFormattedDuration
import com.a.server.presentation.dashboard.main.MainAction
import com.a.server.presentation.dashboard.main.MainState
import com.a.server.presentation.ui.ToggleButtonWithLoading
import com.a.server.presentation.ui.maskedText
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    val isServerOnline = state.server.isRunning
    val isTunnelOnline = state.tunnel.isRunning
    val localBaseUrl = "http://${state.serverConfiguration.host}:${state.serverConfiguration.port}"

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    ) {
        Column(
            modifier = modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.host_24px),
                    contentDescription = null
                )
                Text(
                    text = stringResource(Res.string.info)
                )
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                Text(
                    text = state.server.uptime.toFormattedDuration(),
                    style = MaterialTheme.typography.labelSmall
                )
                Badge(
                    containerColor = if (isServerOnline) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (isServerOnline) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                ) {
                    Text(
                        text = if (isServerOnline) {
                            stringResource(Res.string.online)
                        } else {
                            stringResource(Res.string.offline)
                        }
                    )
                }
                FilledTonalIconButton(
                    onClick = { onAction(MainAction.ToggleInfoSettingsDialog) },
                    enabled = !isServerOnline,
                    content = { Icon(Icons.Rounded.Settings, null) }
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        Text(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = stringResource(Res.string.local_base_url),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = if (isServerOnline) localBaseUrl else stringResource(Res.string.not_available),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = localBaseUrl,
                                message = "Local base URL copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) },
                        enabled = isServerOnline
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        Text(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = stringResource(Res.string.remote_base_url),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = state.tunnel.publicUrl ?: stringResource(Res.string.not_available),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.tunnel.publicUrl ?: "",
                                message = "Remote base URL copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) },
                        enabled = isTunnelOnline
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        Text(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = stringResource(Res.string.api_key),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = maskedText(
                                visible = state.isApiKeyVisible,
                                text = state.serverConfiguration.apiKey
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onAction(MainAction.ToggleApiKeyVisibility) },
                        content = {
                            Icon(
                                imageVector = if (state.isApiKeyVisible) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = null
                            )
                        }
                    )
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.serverConfiguration.apiKey,
                                message = "API Key copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                ToggleButtonWithLoading(
                    checked = isServerOnline,
                    onCheckedChange = { onAction(MainAction.ToggleServer) },
                    text = stringResource(
                        resource = if (isServerOnline) Res.string.stop_server else Res.string.start_server
                    ),
                    isLoading = state.isServerLoading,
                )
                ToggleButtonWithLoading(
                    checked = isTunnelOnline,
                    onCheckedChange = { onAction(MainAction.ToggleTunnel) },
                    text = stringResource(
                        resource = if (isTunnelOnline) Res.string.stop_tunnel else Res.string.start_tunnel
                    ),
                    isLoading = state.isTunnelLoading,
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    InfoCard(
        state = MainState(),
        onAction = {}
    )
}