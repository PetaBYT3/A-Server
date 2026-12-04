package com.a.server.presentation.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

@Composable
fun SimpleAlertDialog(
    modifier: Modifier = Modifier,
    visible: Boolean,
    icon: ImageVector,
    title: String,
    isCrucialAction: Boolean = false,
    confirmButton: () -> Unit,
    dismissButton: () -> Unit,
    content: @Composable () -> Unit
) {
    if (visible) {
        AlertDialog(
            modifier = modifier
                .animateContentSize()
                .padding(15.dp),
            onDismissRequest = dismissButton,
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            ),
            icon = { Icon(icon, null) },
            title = { Text(text = title) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCrucialAction) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (isCrucialAction) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    onClick = confirmButton,
                    content = { Text(text = "Confirm") }
                )
            },
            dismissButton = {
                TextButton(
                    onClick = dismissButton,
                    content = { Text(text = "Cancel") }
                )
            }
        )
    }
}