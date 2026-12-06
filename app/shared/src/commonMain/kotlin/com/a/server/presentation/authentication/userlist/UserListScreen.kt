package com.a.server.presentation.authentication.userlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.delete
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
import aserver.app.shared.generated.resources.search
import aserver.app.shared.generated.resources.users_delete_confirm
import com.a.server.navigation.NavigationKey
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.DirectionalAnimatedVisibility
import com.a.server.presentation.ui.IconButtonGroupSplit
import com.a.server.presentation.ui.IconButtonGroupSplitDefaults
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.SimpleTextFieldSearchBar
import com.a.server.presentation.ui.VisibilityDirection
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AuthenticationListScreen(
    navigationState: NavigationState = koinInject(),
    viewModel: UserListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Content(
        navigationState = navigationState,
        state = state,
        onAction = viewModel::onAction
    )

    SimpleAlertDialog(
        visible = state.isDeleteDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        content = { Text(text = stringResource(Res.string.users_delete_confirm)) },
        isCrucialAction = true,
        confirmButton = {
            viewModel.onAction(UserListAction.Delete)
            viewModel.onAction(UserListAction.DeleteAlertDialog)
        },
        dismissButton = { viewModel.onAction(UserListAction.DeleteAlertDialog) }
    )
}

@Composable
private fun Content(
    navigationState: NavigationState,
    state: UserListState,
    onAction: (UserListAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(start = 15.dp, end = 15.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButtonGroupSplit {
                    FilledTonalIconToggleButton(
                        checked = state.isSearchVisible,
                        onCheckedChange = { onAction(UserListAction.SearchVisibility(it)) },
                        shape = IconButtonGroupSplitDefaults.LeadingShape,
                        content = { Icon(Icons.Rounded.Search, null) }
                    )
                    val isLastStackIsDocs = navigationState.backStack.last()::class == NavigationKey.AuthenticationDocs::class
                    FilledTonalIconToggleButton(
                        checked = isLastStackIsDocs,
                        onCheckedChange = {
                            if (!isLastStackIsDocs) {
                                navigationState.navigateToDetail(NavigationKey.AuthenticationDocs)
                            } else {
                                navigationState.navigateBack()
                            }
                        },
                        shape = IconButtonGroupSplitDefaults.TrailingShape,
                        content = { Icon(Icons.Rounded.DocumentScanner, null) }
                    )
                }
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                FilledIconButton(
                    onClick = {  },
                    content = { Icon(Icons.Rounded.Add, null) }
                )
            }
            DirectionalAnimatedVisibility(
                visible = state.isSearchVisible,
                direction = VisibilityDirection.Bottom
            ) {
                SimpleTextFieldSearchBar(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .fillMaxWidth(),
                    placeholder = stringResource(Res.string.search),
                    query = state.searchQuery,
                    onQueryChange = { onAction(UserListAction.SearchTextField(it)) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .selectableGroup(),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isAuthenticationListLoading) {
                item("isAuthenticationListLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.isAuthenticationListError != null) {
                item("isAuthenticationListError") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.error),
                        message = state.isAuthenticationListError
                    )
                }
                return@LazyColumn
            }
            if (state.filteredAuthenticationList.isEmpty()) {
                item("authenticationListIsEmpty") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.empty)
                    )
                }
                return@LazyColumn
            }
            itemsIndexed(
                items = state.filteredAuthenticationList,
                key = { _, authenticationUi -> authenticationUi.id }
            ) { index, authenticationUi ->
                val targetNavigationKey = NavigationKey.AuthenticationDetail(authenticationUi.id)
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(
                        index = index,
                        count = state.filteredAuthenticationList.size
                    ),
                    selected = navigationState.backStack.lastOrNull() == targetNavigationKey,
                    onClick = { navigationState.navigateToDetail(targetNavigationKey) },
                    leadingContent = {
                        Checkbox(
                            checked = authenticationUi.id in state.selectedAuthenticationId,
                            onCheckedChange = { onAction(UserListAction.Select(authenticationUi.id)) }
                        )
                    },
                    content = {
                        Text(
                            text = authenticationUi.email,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}