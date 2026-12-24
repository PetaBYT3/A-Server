package com.a.server.presentation.dashboard.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowWidthSizeClass
import com.a.server.presentation.dashboard.main.content.mainContent
import com.a.server.presentation.dashboard.main.content.secondaryContent
import com.a.server.presentation.ui.consumeStartSpace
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
    val isOnMobile = currentWindowAdaptiveInfoV2().windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT

    if (isOnMobile) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                mainContent(
                    state = state,
                    onAction = onAction
                )
                secondaryContent(
                    calls = state.calls,
                    onAction = onAction
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.6f),
                contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                mainContent(
                    state = state,
                    onAction = onAction
                )
            }
            val listState = rememberLazyListState()
            var previousTopId by remember {
                mutableStateOf(state.calls.firstOrNull()?.id)
            }
            LaunchedEffect(state.calls.firstOrNull()?.id, state.calls.size) {
                val currentTopId = state.calls.firstOrNull()?.id
                if (currentTopId != null && currentTopId != previousTopId && listState.firstVisibleItemIndex <= 1) {
                    listState.animateScrollToItem(0)
                }
                previousTopId = currentTopId
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(1f)
                    .consumeStartSpace(15.dp),
                state = listState,
                contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                secondaryContent(
                    calls = state.calls,
                    onAction = onAction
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