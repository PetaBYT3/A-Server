package com.a.server.presentation.database.tabledetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.add_row
import aserver.app.shared.generated.resources.delete_row
import aserver.app.shared.generated.resources.delete_table
import aserver.app.shared.generated.resources.row
import aserver.app.shared.generated.resources.row_delete_confirm
import aserver.app.shared.generated.resources.table_delete_confirm
import aserver.app.shared.generated.resources.type
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.presentation.ui.SimpleAlertDialog
import org.jetbrains.compose.resources.stringResource

@Composable
fun TableDetailDialog(
    state: TableDetailState,
    onAction: (TableDetailAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isUpsertRowDialogVisible,
        icon = Icons.Rounded.Add,
        title = stringResource(Res.string.add_row),
        content = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                if (state.rowToUpsert == null) {
                    return@LazyColumn
                }
                itemsIndexed(
                    items = state.rowToUpsert.cells
                ) { index, cellModel ->
                    SegmentedListItem(
                        modifier = Modifier
                            .animateItem(),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        shapes = ListItemDefaults.segmentedShapes(index, state.rowToUpsert.cells.size),
                        overlineContent = {
                            Row(
                                modifier = Modifier
                                    .height(48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    color = when (cellModel.role) {
                                        FieldRole.PRIMARY -> MaterialTheme.colorScheme.primary
                                        FieldRole.FOREIGN -> MaterialTheme.colorScheme.secondary
                                        FieldRole.REGULAR -> MaterialTheme.colorScheme.onSurface
                                    },
                                    text = cellModel.role.name,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        },
                        content = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    modifier = Modifier
                                        .weight(1f),
                                    value = cellModel.type.name,
                                    onValueChange = {},
                                    label = { Text(text = stringResource(Res.string.type)) },
                                    readOnly = true,
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    modifier = Modifier
                                        .weight(1f),
                                    value = cellModel.value ?: "",
                                    onValueChange = {
                                        val action = TableDetailAction.CellValueTextField(
                                            cellName = cellModel.columnName,
                                            cellValue = it
                                        )
                                        onAction(action)
                                    },
                                    label = {
                                        Text(
                                            text = cellModel.columnName
                                        )
                                    },
                                    readOnly = cellModel.role == FieldRole.PRIMARY,
                                    singleLine = true
                                )
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            onAction(TableDetailAction.UpsertRow)
            onAction(TableDetailAction.DismissUpsertRowDialog)
        },
        dismissButton = {
            onAction(TableDetailAction.DismissUpsertRowDialog)
        }
    )

    SimpleAlertDialog(
        visible = state.isDeleteTableDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete_table),
        content = { Text(text = stringResource(Res.string.table_delete_confirm)) },
        isCrucialAction = true,
        confirmButton = {
            onAction(TableDetailAction.DeleteTable)
            onAction(TableDetailAction.DeleteTableDialog)
        },
        dismissButton = {
            onAction(TableDetailAction.DeleteTableDialog)
        }
    )

    SimpleAlertDialog(
        visible = state.isDeleteRowsDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete_row),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = stringResource(Res.string.row_delete_confirm))
                SegmentedListItem(
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    shapes = ListItemDefaults.segmentedShapes(0, 1),
                    leadingContent = { Icon(Icons.Rounded.TableRows, null) },
                    content = {
                        Text(
                            text = "${state.selectedRows.size} ${stringResource(Res.string.row)}"
                        )
                    }
                )
            }
        },
        isCrucialAction = true,
        confirmButton = {
            onAction(TableDetailAction.DeleteRow)
            onAction(TableDetailAction.DeleteRowDialog)
        },
        dismissButton = {
            onAction(TableDetailAction.DeleteRowDialog)
        }
    )
}