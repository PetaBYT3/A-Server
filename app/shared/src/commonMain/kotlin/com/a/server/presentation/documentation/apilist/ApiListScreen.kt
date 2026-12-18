package com.a.server.presentation.documentation.apilist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.a.server.navigation.NavigationKey
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.appBaseSegmentedListItemColor
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ApiListScreen(
    navigationState: NavigationState = koinInject(),
    viewModel: ApiListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Content(
        navigationState = navigationState,
        state = state
    )
}

@Composable
private fun Content(
    navigationState: NavigationState,
    state: ApiListState
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 15.dp, end = 15.dp)
        ) {
            FilledTonalIconToggleButton(
                checked = false,
                onCheckedChange = {},
                content = { Icon(Icons.Rounded.Search, null) }
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            itemsIndexed(
                items = state.apis
            ) { index, apiModel ->
                val targetNavigation = NavigationKey.ApiDetailScreen(apiModel.api)
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(index, state.apis.size),
                    selected = navigationState.backStack.last() == targetNavigation,
                    onClick = { navigationState.replaceCurrentIfSame(targetNavigation) },
                    leadingContent = { Icon(apiModel.icon.asIcon(), null) },
                    content = { Text(text = stringResource(apiModel.title)) }
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    Content(
        navigationState = NavigationState(),
        state = ApiListState()
    )
}