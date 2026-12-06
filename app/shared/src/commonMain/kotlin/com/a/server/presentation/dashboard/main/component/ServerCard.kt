package com.a.server.presentation.dashboard.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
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
import aserver.app.shared.generated.resources.host
import aserver.app.shared.generated.resources.host_24px
import aserver.app.shared.generated.resources.offline
import aserver.app.shared.generated.resources.online
import aserver.app.shared.generated.resources.port
import aserver.app.shared.generated.resources.start
import aserver.app.shared.generated.resources.stop
import com.a.server.presentation.ui.ToggleButtonWithLoading
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ServerCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isOnline: Boolean,
    uptime: String,
    host: String,
    onHostChange: (String) -> Unit,
    port: String,
    onPortChange: (String) -> Unit,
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
                    imageVector = vectorResource(Res.drawable.host_24px),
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
                        text = stringResource(Res.string.host),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = host,
                        style = MaterialTheme.typography.displaySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text(
                        text = stringResource(Res.string.port),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = port,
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
                    content = { Icon(Icons.Rounded.Edit, null) }
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    ServerCard(
        isOnline = false,
        uptime = "00:00:00, 00 Days",
        host = "0.0.0.0",
        onHostChange = {},
        port = "8080",
        onPortChange = {},
        onToggleClick = {}
    )
}