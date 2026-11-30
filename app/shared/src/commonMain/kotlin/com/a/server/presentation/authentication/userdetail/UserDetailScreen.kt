package com.a.server.presentation.authentication.userdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.created_at
import aserver.app.shared.generated.resources.delete
import aserver.app.shared.generated.resources.email
import aserver.app.shared.generated.resources.id
import aserver.app.shared.generated.resources.password
import aserver.app.shared.generated.resources.users_delete_confirm
import aserver.app.shared.generated.resources.warning
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.SimpleAlertDialog
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AuthenticationDetailScreen(
    authId: String,
    navigationState: NavigationState = koinInject(),
    viewModel: UserDetailViewModel = koinViewModel(
        parameters = {
            parametersOf(authId)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        navigationState = navigationState,
        state = state,
        onAction = onAction
    )

    SimpleAlertDialog(
        visible = state.isDialogAlertDeleteAuthenticationVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        content = { Text(text = stringResource(Res.string.users_delete_confirm)) },
        isCrucialAction = true,
        confirmButton = {
            onAction(UserDetailAction.DialogAlertDeleteAuthentication)
            onAction(UserDetailAction.DeleteAuthentication)
        },
        dismissButton = { onAction(UserDetailAction.DialogAlertDeleteAuthentication) }
    )
}

@Composable
private fun Content(
    navigationState: NavigationState,
    state: UserDetailState,
    onAction: (UserDetailAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 15.dp, end = 15.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                onClick = { onAction(UserDetailAction.DialogAlertDeleteAuthentication) },
                content = { Text(text = stringResource(Res.string.delete)) }
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isAuthLoading) {
                item("isAuthLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.isAuthError != null) {
                item("isAuthError") {
                    MessageCard(
                        modifier = Modifier
                            .animateItem(),
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.warning),
                        message = state.isAuthError
                    )
                }
                return@LazyColumn
            }
            item("authenticationId") {
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(0, 4),
                    overlineContent = { Text(text = stringResource(Res.string.id)) },
                    content = {
                        Text(
                            text = state.authentication?.id ?: "",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
            item("authenticationEmail") {
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(1, 4),
                    overlineContent = { Text(text = stringResource(Res.string.email)) },
                    content = {
                        Text(
                            text = state.authentication?.email ?: "",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
            item("authenticationPassword") {
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(2, 4),
                    overlineContent = { Text(text = stringResource(Res.string.password)) },
                    content = {
                        Text(
                            text = state.authentication?.password ?: "",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
            item("authenticationCreated") {
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shapes = ListItemDefaults.segmentedShapes(3, 4),
                    overlineContent = { Text(text = stringResource(Res.string.created_at)) },
                    content = {
                        Text(
                            text = state.authentication?.createdAt ?: "",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
        state = UserDetailState(
            isAuthLoading = false,
        ),
        onAction = {  }
    )
}