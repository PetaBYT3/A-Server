package com.a.server.presentation.documentation.apilist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.search
import com.a.server.navigation.NavigationKey
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.FadeAnimatedContent
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.SimpleTextFieldSearchBar
import com.a.server.presentation.ui.appSegmentedListItemColorBase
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
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun Content(
    navigationState: NavigationState,
    state: ApiListState,
    onAction: (ApiListAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .height(55.dp)
                .padding(start = 15.dp, end = 15.dp)
        ) {
            FadeAnimatedContent(
                targetState = state.isSearchTextFieldVisible
            ) { animatedContentState ->
                when (animatedContentState) {
                    true -> {
                        SimpleTextFieldSearchBar(
                            modifier = Modifier
                                .fillMaxSize(),
                            placeholder = stringResource(Res.string.search),
                            query = state.searchQuery,
                            onQueryChange = { onAction(ApiListAction.SearchTextField(it)) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { onAction(ApiListAction.ToggleSearchTextField) },
                                    content = { Icon(Icons.Rounded.Close, null) }
                                )
                            }
                        )
                    }
                    false -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                            )
                            FilledTonalIconButton(
                                onClick = { onAction(ApiListAction.ToggleSearchTextField) },
                                content = { Icon(Icons.Rounded.Search, null) }
                            )
                        }
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isApisLoading) {
                item("isApisLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.filteredApis.isEmpty()) {
                item("isApisEmpty") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.QuestionMark,
                        title = stringResource(Res.string.empty)
                    )
                }
                return@LazyColumn
            }
            itemsIndexed(
                items = state.filteredApis
            ) { index, apiModel ->
                val targetNavigation = NavigationKey.ApiDetailScreen(apiModel.api)
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = appSegmentedListItemColorBase(),
                    shapes = appSegmentedListItemShape(index, state.filteredApis.size),
                    selected = navigationState.backStack.last() == targetNavigation,
                    onClick = { navigationState.replaceCurrentIfSame(targetNavigation) },
                    leadingContent = { Icon(apiModel.icon.asIcon(), null) },
                    content = { Text(text = apiModel.title) },
                    trailingContent = {
                        Spacer(
                            modifier = Modifier
                                .height(40.dp)
                        )
                    }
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
        state = ApiListState(),
        onAction = {}
    )
}