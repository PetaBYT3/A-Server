package com.a.server.presentation.storage.folderlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.create_folder
import aserver.app.shared.generated.resources.delete
import aserver.app.shared.generated.resources.folders_delete_confirm
import aserver.app.shared.generated.resources.name
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.appSegmentedListItemColorHigh
import com.a.server.presentation.ui.appSegmentedListItemShape
import com.a.server.presentation.ui.filterNumberInput
import org.jetbrains.compose.resources.stringResource

@Composable
fun FolderListDialog(
    state: FolderListState,
    onAction: (FolderListAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isUpsertFolderDialogVisible,
        icon = Icons.Rounded.Add,
        title = stringResource(Res.string.create_folder),
        confirmButton = {
            onAction(FolderListAction.UpsertFolder)
            onAction(FolderListAction.ToggleUpsertFolderDialog)
        },
        dismissButton = { onAction(FolderListAction.ToggleUpsertFolderDialog) }
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            label = { Text(text = stringResource(Res.string.name)) },
            value = state.folderToUpsert.name,
            onValueChange = { onAction(FolderListAction.FolderNameToUpsertTextField(it)) }
        )
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            label = { Text(text = "Max File Size Megabytes") },
            value = state.folderToUpsert.maxFileSizeMegabyte.toString(),
            onValueChange = {
                onAction(FolderListAction.FolderMaxSizeToUpsertTextField(filterNumberInput(it).toInt()))
            }
        )
    }

    SimpleAlertDialog(
        visible = state.isDeleteFolderDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        confirmButton = {
            onAction(FolderListAction.ToggleDeleteFolderDialog())
            onAction(FolderListAction.DeleteFolder)
        },
        dismissButton = { onAction(FolderListAction.ToggleDeleteFolderDialog()) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.folders_delete_confirm)
            )
            SegmentedListItem(
                colors = appSegmentedListItemColorHigh(),
                shapes = appSegmentedListItemShape(0, 1),
                leadingContent = { Icon(Icons.Rounded.Folder, null) },
                content = { Text(text = state.folderToDelete.name) }
            )
        }
    }
}