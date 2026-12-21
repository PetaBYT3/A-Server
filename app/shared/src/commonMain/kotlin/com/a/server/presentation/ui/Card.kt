package com.a.server.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun appPrimaryCardColor(): CardColors {
    return CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
fun appSurfaceCardColor(): CardColors {
    return CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
}

@Composable
fun MessageCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    message: String? = null
) {
    Card(
        modifier = modifier,
        colors = appSurfaceCardColor()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                modifier = Modifier
                    .size(35.dp),
                imageVector = icon,
                contentDescription = null
            )
            Text(
                color = MaterialTheme.colorScheme.onSurface,
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (message != null) {
                Text(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = message,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    MessageCard(
        icon = Icons.Rounded.Warning,
        title = "Warning",
        message = "Message Preview"
    )
}