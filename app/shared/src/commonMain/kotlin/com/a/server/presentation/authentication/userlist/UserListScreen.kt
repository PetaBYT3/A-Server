package com.a.server.presentation.authentication.userlist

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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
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
fun AuthenticationListScreen(
    navigationState: NavigationState = koinInject(),
    viewModel: UserListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        navigationState = navigationState,
        state = state,
        onAction = onAction
    )

    UserListDialog(
        state = state,
        onAction = onAction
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
                            onQueryChange = { onAction(UserListAction.SearchTextField(it)) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { onAction(UserListAction.ToggleSearchTextField) },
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
                                onClick = { onAction(UserListAction.ToggleSearchTextField) },
                                content = { Icon(Icons.Rounded.Search, null) }
                            )
                        }
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .selectableGroup(),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isUsersLoading) {
                item("isAuthenticationListLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.isUsersError != null) {
                item("isAuthenticationListError") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.error),
                        message = state.isUsersError
                    )
                }
                return@LazyColumn
            }
            if (state.filteredUsers.isEmpty()) {
                item("authenticationListIsEmpty") {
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
                items = state.filteredUsers,
                key = { _, userModel -> userModel.id }
            ) { index, userModel ->
                val targetNavigationKey = NavigationKey.AuthenticationDetail(userModel.id)
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = appSegmentedListItemColorBase(),
                    shapes = appSegmentedListItemShape(index, state.filteredUsers.size),
                    selected = navigationState.backStack.last() == targetNavigationKey,
                    onClick = { navigationState.navigateToDetail(targetNavigationKey) },
                    leadingContent = { Icon(Icons.Rounded.Person, null) },
                    content = {
                        Text(
                            text = userModel.email,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingContent = {
                        IconButton(
                            onClick = { onAction(UserListAction.ToggleDeleteUserDialog(userModel)) },
                            content = { Icon(Icons.Rounded.Delete, null) }
                        )
                    }
                )
            }
        }
    }
}