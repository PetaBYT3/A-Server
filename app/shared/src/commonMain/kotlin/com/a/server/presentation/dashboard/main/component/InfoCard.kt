package com.a.server.presentation.dashboard.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import aserver.app.shared.generated.resources.offline
import aserver.app.shared.generated.resources.online
import aserver.app.shared.generated.resources.remote_base_url
import aserver.app.shared.generated.resources.server_not_started
import aserver.app.shared.generated.resources.tunnel_not_started
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    uptime: String,
    isOnline: Boolean,
    localUrl: String,
    onServerSettingsClick: () -> Unit,
    remoteUrl: String?,
    apiKey: String,
    onGenerateApiKey: () -> Unit,
    onCopyApiKey: () -> Unit,
    isGenerating: Boolean
) {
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
                    text = uptime,
                    style = MaterialTheme.typography.labelSmall
                )
                Badge(
                    containerColor = if (isOnline) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (isOnline) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                ) {
                    Text(
                        text = if (isOnline) {
                            stringResource(Res.string.online)
                        } else {
                            stringResource(Res.string.offline)
                        }
                    )
                }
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
                            text = if (isOnline) localUrl else stringResource(Res.string.server_not_started),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onServerSettingsClick,
                        content = { Icon(Icons.Rounded.Settings, null) },
                        enabled = !isOnline
                    )
                    IconButton(
                        onClick = {},
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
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
                            text = remoteUrl ?: stringResource(Res.string.tunnel_not_started),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {},
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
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
                            text = apiKey,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onGenerateApiKey,
                        content = { Icon(Icons.Rounded.Refresh, null) },
                        enabled = !isGenerating
                    )
                    IconButton(
                        onClick = onCopyApiKey,
                        content = { Icon(Icons.Rounded.ContentCopy, null) }
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    InfoCard(
        localUrl = "http://0.0.0.0:8080",
        remoteUrl = "https://ambade-tukam.com",
        apiKey = "88a9sd899wa898asd89a8w89as89sds",
        uptime = "",
        isOnline = true,
        onGenerateApiKey = {},
        isGenerating = false,
        onServerSettingsClick = {},
        onCopyApiKey = {}
    )
}