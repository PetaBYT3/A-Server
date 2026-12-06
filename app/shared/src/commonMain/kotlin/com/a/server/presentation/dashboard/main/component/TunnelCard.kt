package com.a.server.presentation.dashboard.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.base_url
import aserver.app.shared.generated.resources.offline
import aserver.app.shared.generated.resources.online
import aserver.app.shared.generated.resources.start
import aserver.app.shared.generated.resources.stop
import aserver.app.shared.generated.resources.tunnel_not_started
import com.a.server.presentation.ui.ToggleButtonWithLoading
import org.jetbrains.compose.resources.stringResource

@Composable
fun TunnelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isOnline: Boolean,
    uptime: String,
    baseUrl: String,
    onToggleClick: () -> Unit,
    isLoading: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier
                        .size(35.dp),
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null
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
            Row(
                modifier = Modifier
                    .padding(start = 2.5.dp, end = 2.5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text(
                        text = stringResource(Res.string.base_url),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = baseUrl.ifBlank { stringResource(Res.string.tunnel_not_started) },
                        style = MaterialTheme.typography.displaySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleButtonWithLoading(
                    modifier = Modifier
                        .weight(1f),
                    checked = isOnline,
                    onCheckedChange = { onToggleClick() },
                    text = if (isOnline) {
                        stringResource(Res.string.stop)
                    } else {
                        stringResource(Res.string.start)
                    },
                    isLoading = isLoading
                )
                FilledTonalIconButton(
                    onClick = {},
                    content = { Icon(Icons.Rounded.ContentCopy, null) }
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    TunnelCard(
        isOnline = true,
        uptime = "00:00:00, 00 Days",
        baseUrl = "https://ambatukam.com",
        onToggleClick = {}
    )
}