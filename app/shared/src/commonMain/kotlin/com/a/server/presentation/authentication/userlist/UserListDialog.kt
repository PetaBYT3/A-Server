package com.a.server.presentation.authentication.userlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.delete
import aserver.app.shared.generated.resources.not_available
import aserver.app.shared.generated.resources.users_delete_confirm
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.appSegmentedListItemColorHigh
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserListDialog(
    state: UserListState,
    onAction: (UserListAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isDeleteUserDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        confirmButton = {
            onAction(UserListAction.ToggleDeleteUserDialog(state.userToDelete))
            onAction(UserListAction.DeleteUser)
        },
        dismissButton = {
            onAction(UserListAction.ToggleDeleteUserDialog(null))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(Res.string.users_delete_confirm))
            SegmentedListItem(
                colors = appSegmentedListItemColorHigh(),
                shapes = appSegmentedListItemShape(0, 1),
                leadingContent = { Icon(Icons.Rounded.Person, null) },
                content = {
                    Text(text = state.userToDelete?.email ?: stringResource(Res.string.not_available))
                }
            )
        }
    }
}