package com.a.server.presentation.storage.filelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.delete
import aserver.app.shared.generated.resources.file_delete_confirm
import aserver.app.shared.generated.resources.files_delete_confirm
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.appSegmentedListItemColorHigh
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource

@Composable
fun FileListDialog(
    state: FileListState,
    onAction: (FileListAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isDeleteAllFileDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        confirmButton = {
            onAction(FileListAction.ToggleDeleteAllFileDialog)
            onAction(FileListAction.DeleteAllFile)
        },
        dismissButton = {
            onAction(FileListAction.ToggleDeleteAllFileDialog)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(Res.string.files_delete_confirm))
        }
    }

    SimpleAlertDialog(
        visible = state.isDeleteFileDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete),
        confirmButton = {
            onAction(FileListAction.ToggleDeleteFileDialog())
            onAction(FileListAction.DeleteFile)
        },
        dismissButton = {
            onAction(FileListAction.ToggleDeleteFileDialog())
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(Res.string.file_delete_confirm))
            SegmentedListItem(
                colors = appSegmentedListItemColorHigh(),
                shapes = appSegmentedListItemShape(0, 1),
                leadingContent = { Icon(Icons.Rounded.InsertDriveFile, null) },
                content = {
                    Text(
                        text = state.fileToDelete.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingContent = { Text(text = state.fileToDelete.size) }
            )
        }
    }
}