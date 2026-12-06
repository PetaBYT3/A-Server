package com.a.server.presentation.dashboard.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowWidthSizeClass
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.api_key
import aserver.app.shared.generated.resources.authentication
import aserver.app.shared.generated.resources.database
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.storage
import com.a.server.core.util.toFormattedDate
import com.a.server.presentation.dashboard.main.component.MainCard
import com.a.server.presentation.dashboard.main.component.ServerCard
import com.a.server.presentation.dashboard.main.component.TunnelCard
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardMainScreen(
    viewModel: MainViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Content(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun Content(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    val adaptiveInfo = currentWindowAdaptiveInfoV2().windowSizeClass
    val windowSize = adaptiveInfo.windowWidthSizeClass
    val isOnMobile = windowSize == WindowWidthSizeClass.COMPACT

    if (isOnMobile) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            mainItem(
                state = state,
                onAction = onAction
            )
            secondaryItem(
                state = state,
                onAction = onAction
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 15.dp, end = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.65f),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                mainItem(
                    state = state,
                    onAction = onAction
                )
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(1f),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                secondaryItem(
                    state = state,
                    onAction = onAction
                )
            }
        }
    }
}

private fun LazyListScope.mainItem(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    item("apiKeyTextField") {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            value = "",
            onValueChange = {},
            leadingIcon = { Icon(Icons.Rounded.Key, null) },
            label = { Text(text = stringResource(Res.string.api_key)) },
            trailingIcon = {
                IconButton(
                    onClick = {},
                    content = { Icon(Icons.Rounded.ContentCopy, null) }
                )
            }
        )
    }
    item("serverCard") {
        ServerCard(
            modifier = Modifier
                .animateItem(),
            isOnline = state.serverState.isRunning,
            uptime = state.serverState.uptime.toFormattedDate(),
            host = state.serverHost,
            onHostChange = { onAction(MainAction.Host(it)) },
            port = state.serverPort,
            onPortChange = { onAction(MainAction.Port(it)) },
            onToggleClick = { onAction(MainAction.ToggleServer) },
            isLoading = state.isServerLoading
        )
    }
    item("tunnelCard") {
        TunnelCard(
            modifier = Modifier
                .animateItem(),
            isOnline = state.tunnelState.isRunning,
            uptime = state.tunnelState.uptime.toFormattedDate(),
            baseUrl = state.tunnelState.publicUrl ?: "",
            onToggleClick = { onAction(MainAction.ToggleTunnel) },
            isLoading = state.isTunnelLoading
        )
    }
}

private fun LazyListScope.secondaryItem(
    state: MainState,
    onAction: (MainAction) -> Unit
) {
    item("authenticationCard") {
        MainCard(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            icon = Icons.Rounded.Lock,
            title = stringResource(Res.string.authentication),
            content = {},
            trailingContent = {}
        )
    }
    item("databaseCard") {
        MainCard(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            icon = vectorResource(Res.drawable.database_24px),
            title = stringResource(Res.string.database),
            content = {},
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
            content = {},
            trailingContent = {}
        )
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