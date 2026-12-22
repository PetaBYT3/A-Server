package com.a.server.presentation.database.tablelist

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
import aserver.app.shared.generated.resources.search
import aserver.app.shared.generated.resources.table_24
import com.a.server.navigation.NavigationKey
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.FadeAnimatedContent
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.SimpleTextFieldSearchBar
import com.a.server.presentation.ui.appPrimaryIconButtonColors
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TableListScreen(
    navigationState: NavigationState = koinInject(),
    viewModel: TableListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        navigationState = navigationState,
        state = state,
        onAction = onAction
    )

    TableListDialog(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun Content(
    navigationState: NavigationState,
    state: TableListState,
    onAction: (TableListAction) -> Unit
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
                            onQueryChange = { onAction(TableListAction.SearchTextField(it)) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { onAction(TableListAction.ToggleSearchTextField) },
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
                            IconButton(
                                colors = appPrimaryIconButtonColors(),
                                onClick = { onAction(TableListAction.ShowUpsertTableDialog) },
                                content = { Icon(Icons.Rounded.Add, null) }
                            )
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                            )
                            FilledTonalIconButton(
                                onClick = { navigationState.navigateTo(NavigationKey.SchemaScreen) },
                                content = { Icon(Icons.Rounded.Schema, null) }
                            )
                            val isLastStackExecuteSql =
                                navigationState.backStack.last()::class == NavigationKey.ExecuteSqlScreen::class
                            FilledTonalIconToggleButton(
                                checked = isLastStackExecuteSql,
                                onCheckedChange = {
                                    if (isLastStackExecuteSql) {
                                        navigationState.navigateBack()
                                    } else {
                                        navigationState.replaceCurrentIf(
                                            targetNavigation = NavigationKey.ExecuteSqlScreen,
                                            targetReplace = NavigationKey.TableDetailScreen("")
                                        )
                                    }
                                },
                                content = { Icon(Icons.Rounded.Terminal, null) }
                            )
                            FilledTonalIconButton(
                                onClick = { onAction(TableListAction.ToggleSearchTextField) },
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
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isTablesLoading) {
                item("isTableListLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.isTablesError != null) {
                item("isTableListError") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.error),
                        message = state.isTablesError
                    )
                }
                return@LazyColumn
            }
            if (state.filteredTables.isEmpty()) {
                item("empty") {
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
                items = state.filteredTables,
                key = { _, tableWithFieldsModel -> tableWithFieldsModel.table.name }
            ) { index, tableWithFieldsModel ->
                val targetNavigationKey = NavigationKey.TableDetailScreen(tableWithFieldsModel.table.name)
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(index, state.filteredTables.size),
                    selected = navigationState.backStack.lastOrNull() == targetNavigationKey,
                    onClick = {
                        navigationState.navigateToDetail(targetNavigationKey)
                    },
                    leadingContent = {
                        Icon(vectorResource(Res.drawable.table_24), null)
                    },
                    content = {
                        Text(
                            text = tableWithFieldsModel.table.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingContent = {
                        IconButton(
                            onClick = { onAction(TableListAction.ShowDeleteTableDialog(tableWithFieldsModel)) },
                            content = { Icon(Icons.Rounded.Delete, null) }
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
        state = TableListState(
            isTablesLoading = false
        ),
        onAction = {}
    )
}