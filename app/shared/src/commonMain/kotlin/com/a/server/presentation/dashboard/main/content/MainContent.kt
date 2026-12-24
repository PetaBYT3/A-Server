package com.a.server.presentation.dashboard.main.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.api_key
import aserver.app.shared.generated.resources.audience
import aserver.app.shared.generated.resources.authentication
import aserver.app.shared.generated.resources.database
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.host_24px
import aserver.app.shared.generated.resources.info
import aserver.app.shared.generated.resources.issuer
import aserver.app.shared.generated.resources.local_base_url
import aserver.app.shared.generated.resources.not_available
import aserver.app.shared.generated.resources.offline
import aserver.app.shared.generated.resources.online
import aserver.app.shared.generated.resources.operations
import aserver.app.shared.generated.resources.remote_base_url
import aserver.app.shared.generated.resources.secret
import aserver.app.shared.generated.resources.size
import aserver.app.shared.generated.resources.start_server
import aserver.app.shared.generated.resources.start_tunnel
import aserver.app.shared.generated.resources.stop_server
import aserver.app.shared.generated.resources.stop_tunnel
import aserver.app.shared.generated.resources.storage
import aserver.app.shared.generated.resources.storage_path
import aserver.app.shared.generated.resources.tables
import aserver.app.shared.generated.resources.total_operation
import aserver.app.shared.generated.resources.total_table
import aserver.app.shared.generated.resources.used_storage
import com.a.server.presentation.dashboard.main.MainAction
import com.a.server.presentation.dashboard.main.MainState
import com.a.server.presentation.ui.ToggleButtonWithLoading
import com.a.server.presentation.ui.appSegmentedListItemColorBase
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

fun LazyListScope.mainContent(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    item("infoItem") {
        Column(
            modifier = Modifier
                .padding(bottom = 15.dp - ListItemDefaults.SegmentedGap),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            val totalData = 4
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(0, totalData),
                leadingContent = { Icon(vectorResource(Res.drawable.host_24px), null) },
                content = { Text(text = stringResource(Res.string.info)) },
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = state.main.uptime,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Badge(
                            containerColor = if (state.main.isServerOnline) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            contentColor = if (state.main.isServerOnline) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        ) {
                            Text(
                                text = stringResource(
                                    resource = if (state.main.isServerOnline) Res.string.online else Res.string.offline
                                )
                            )
                        }
                        IconButton(
                            onClick = { onAction(MainAction.ToggleMainConfigDialog) },
                            content = { Icon(Icons.Rounded.Settings, null) },
                            enabled = !state.main.isServerOnline
                        )
                    }
                }
            )
            val localUrl = state.main.localUrl ?: stringResource(Res.string.not_available)
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(1, totalData),
                overlineContent = { Text(text = stringResource(Res.string.local_base_url)) },
                content = {
                    Text(
                        text = localUrl,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = localUrl,
                                message = "Local base URL copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) },
                        enabled = state.main.localUrl != null
                    )
                }
            )
            val publicUrl = state.main.publicUrl ?: stringResource(Res.string.not_available)
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(2, totalData),
                overlineContent = { Text(text = stringResource(Res.string.remote_base_url)) },
                content = {
                    Text(
                        text = publicUrl,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = publicUrl,
                                message = "Remote base URL copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) },
                        enabled = state.main.publicUrl != null
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(3, totalData),
                overlineContent = { Text(text = stringResource(Res.string.api_key)) },
                content = {
                    Text(
                        text = state.main.apiKey.ifBlank { stringResource(Res.string.not_available) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.main.apiKey,
                                message = "API Key copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            )
            Row(
                modifier = Modifier
                    .padding(top = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                ToggleButtonWithLoading(
                    checked = state.main.isServerOnline,
                    onCheckedChange = { onAction(MainAction.ToggleServer) },
                    text = stringResource(
                        resource = if (state.main.isServerOnline) Res.string.stop_server else Res.string.start_server
                    ),
                    isLoading = state.isServerLoading,
                )
                ToggleButtonWithLoading(
                    checked = state.main.isTunnelOnline,
                    onCheckedChange = { onAction(MainAction.ToggleTunnel) },
                    text = stringResource(
                        resource = if (state.main.isTunnelOnline) Res.string.stop_tunnel else Res.string.start_tunnel
                    ),
                    isLoading = state.isTunnelLoading,
                )
            }
        }
    }
    item("authenticationItem") {
        Column(
            modifier = Modifier
                .padding(bottom = 15.dp - ListItemDefaults.SegmentedGap),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            val totalData = 4
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(0, totalData),
                leadingContent = { Icon(Icons.Rounded.Lock, null) },
                content = { Text(text = stringResource(Res.string.authentication)) },
                trailingContent = {
                    Row {
                        IconButton(
                            onClick = { onAction(MainAction.ToggleAuthenticationDialog) },
                            content = { Icon(Icons.Rounded.Settings, null) },
                            enabled = !state.main.isServerOnline
                        )
                    }
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(1, totalData),
                overlineContent = { Text(text = stringResource(Res.string.secret)) },
                content = {
                    Text(
                        text = state.authentication.secret.ifBlank { stringResource(Res.string.not_available) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.authentication.secret,
                                message = "Secret copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(2, totalData),
                overlineContent = { Text(text = stringResource(Res.string.issuer)) },
                content = {
                    Text(
                        text = state.authentication.issuer.ifBlank { stringResource(Res.string.not_available) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.authentication.issuer,
                                message = "Issuer copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(3, totalData),
                overlineContent = { Text(text = stringResource(Res.string.audience)) },
                content = {
                    Text(
                        text = state.authentication.audience.ifBlank { stringResource(Res.string.not_available) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = {
                            val action = MainAction.CopyText(
                                text = state.authentication.audience,
                                message = "Audience copied"
                            )
                            onAction(action)
                        },
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            )
        }
    }
    item("databaseItem") {
        Column(
            modifier = Modifier
                .padding(bottom = 15.dp - ListItemDefaults.SegmentedGap),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            val totalData = 4
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(0, totalData),
                leadingContent = { Icon(vectorResource(Res.drawable.database_24px), null) },
                content = { Text(text = stringResource(Res.string.database)) }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(1, totalData),
                overlineContent = { Text(text = stringResource(Res.string.total_table)) },
                content = {
                    Text(
                        text = "${state.database.tables} ${stringResource(Res.string.tables)}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(2, totalData),
                overlineContent = { Text(text = stringResource(Res.string.total_operation)) },
                content = {
                    Text(
                        text = "${state.database.operations} ${stringResource(Res.string.operations)}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(3, totalData),
                overlineContent = { Text(text = stringResource(Res.string.size)) },
                content = {
                    Text(
                        text = state.database.size,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
    item("storageItem") {
        Column(
            modifier = Modifier
                .padding(bottom = 15.dp - ListItemDefaults.SegmentedGap),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            val totalData = 3
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(0, totalData),
                leadingContent = { Icon(Icons.Rounded.Storage, null) },
                content = { Text(text = stringResource(Res.string.storage)) }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(1, totalData),
                overlineContent = { Text(text = stringResource(Res.string.storage_path)) },
                content = {
                    Text(
                        text = state.storage.storagePath,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorBase(),
                shapes = appSegmentedListItemShape(2, totalData),
                overlineContent = { Text(text = stringResource(Res.string.used_storage)) },
                content = {
                    Text(
                        text = "${state.storage.usedSize} / ${state.storage.totalSize}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 15.dp, end = 15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {

    }
}

@Composable
@Preview
private fun Preview() {
    MainContent(
        state = MainState(),
        onAction = {}
    )
}