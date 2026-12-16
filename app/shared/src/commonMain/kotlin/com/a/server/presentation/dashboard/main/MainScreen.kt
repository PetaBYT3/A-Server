package com.a.server.presentation.dashboard.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.audience
import aserver.app.shared.generated.resources.authentication
import aserver.app.shared.generated.resources.database
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.issuer
import aserver.app.shared.generated.resources.not_available
import aserver.app.shared.generated.resources.secret
import aserver.app.shared.generated.resources.start_server
import aserver.app.shared.generated.resources.start_tunnel
import aserver.app.shared.generated.resources.stop_server
import aserver.app.shared.generated.resources.stop_tunnel
import aserver.app.shared.generated.resources.storage
import aserver.app.shared.generated.resources.storage_path
import aserver.app.shared.generated.resources.total_table
import aserver.app.shared.generated.resources.used_storage
import com.a.server.core.manager.SystemManager
import com.a.server.core.util.toFormattedDuration
import com.a.server.core.util.toReadableSize
import com.a.server.presentation.dashboard.main.component.InfoCard
import com.a.server.presentation.dashboard.main.component.InfoItem
import com.a.server.presentation.dashboard.main.component.MainCard
import com.a.server.presentation.ui.ToggleButtonWithLoading
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardMainScreen(
    viewModel: MainViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        state = state,
        onAction = onAction
    )

    MainDialog(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun Content(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    val systemManager = remember { SystemManager() }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .height(48.5.dp)
                .padding(start = 15.dp, end = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .weight(1f)
            )
            val isServerRunning = state.serverState.isRunning
            ToggleButtonWithLoading(
                checked = isServerRunning,
                onCheckedChange = { onAction(MainAction.ToggleServer) },
                text = stringResource(
                    resource = if (isServerRunning) Res.string.stop_server else Res.string.start_server
                ),
                isLoading = state.isServerLoading,
            )
            val isTunnelRunning = state.tunnelState.isRunning
            ToggleButtonWithLoading(
                checked = state.tunnelState.isRunning,
                onCheckedChange = { onAction(MainAction.ToggleTunnel) },
                text = stringResource(
                    resource = if (isTunnelRunning) Res.string.stop_tunnel else Res.string.start_tunnel
                ),
                isLoading = state.isTunnelLoading,
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item("serverInfo") {
                InfoCard(
                    uptime = state.serverState.uptime.toFormattedDuration(),
                    isOnline = state.serverState.isRunning,
                    remoteUrl = state.tunnelState.publicUrl,
                    onServerSettingsClick = { onAction(MainAction.ShowAndDismissServerSettingsDialog) },
                    localUrl = "http://${state.serverHost}:${state.serverPort}",
                    apiKey = state.apiKey,
                    onGenerateApiKey = { onAction(MainAction.GenerateApiKey) },
                    onCopyApiKey = { systemManager.copyText(state.apiKey) },
                    isGenerating = state.isGenerateApiKeyLoading
                )
            }
            item("authenticationCard") {
                MainCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    icon = Icons.Rounded.Lock,
                    title = stringResource(Res.string.authentication),
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            InfoItem(
                                title = stringResource(Res.string.secret),
                                content = state.jwtConfigurationModel.secret.ifBlank { stringResource(Res.string.not_available) }
                            )
                            InfoItem(
                                title = stringResource(Res.string.issuer),
                                content = state.jwtConfigurationModel.issuer.ifBlank { stringResource(Res.string.not_available) }
                            )
                            InfoItem(
                                title = stringResource(Res.string.audience),
                                content = state.jwtConfigurationModel.audience.ifBlank { stringResource(Res.string.not_available) }
                            )
                        }
                    },
                    trailingContent = {
                        IconButton(
                            onClick = { onAction(MainAction.ShowAndDismissJwtConfigurationDialog) },
                            content = { Icon(Icons.Rounded.Settings, null) }
                        )
                    }
                )
            }
            item("databaseCard") {
                MainCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    icon = vectorResource(Res.drawable.database_24px),
                    title = stringResource(Res.string.database),
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            InfoItem(
                                title = stringResource(Res.string.total_table),
                                content = state.totalTable.toString()
                            )
                        }
                    },
                    trailingContent = {}
                )
            }
            item("storageCard") {
                MainCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    icon = Icons.Rounded.Storage,
                    title = stringResource(Res.string.storage),
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InfoItem(
                                title = stringResource(Res.string.storage_path),
                                content = state.storageState.storagePath
                            )
                            InfoItem(
                                title = stringResource(Res.string.used_storage),
                                content = buildString {
                                    append(state.storageState.usedSpace.toReadableSize())
                                    append(" / ")
                                    append(state.storageState.totalSpace.toReadableSize())
                                }
                            )
                            LinearWavyProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                progress = {
                                    val totalSize = state.storageState.totalSpace
                                    val usedSize = state.storageState.usedSpace
                                    val clampedUsed = usedSize.coerceIn(0L, totalSize)

                                    if (usedSize <= 0L) {
                                        0f
                                    } else {
                                        (clampedUsed.toDouble() / totalSize.toDouble()).toFloat().coerceIn(0f, 1f)
                                    }
                                }
                            )
                        }
                    },
                    trailingContent = {}
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    Content(
        state = MainState(),
        onAction = {}
    )
}