package com.a.server.presentation.database.tablelist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ChangeCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.add_field
import aserver.app.shared.generated.resources.add_table
import aserver.app.shared.generated.resources.column_ref
import aserver.app.shared.generated.resources.delete_table
import aserver.app.shared.generated.resources.field_name
import aserver.app.shared.generated.resources.on_delete
import aserver.app.shared.generated.resources.table_24
import aserver.app.shared.generated.resources.table_delete_confirm
import aserver.app.shared.generated.resources.table_name
import aserver.app.shared.generated.resources.table_ref
import aserver.app.shared.generated.resources.type
import com.a.server.domain.model.sqlite.Action
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.presentation.ui.DirectionalAnimatedVisibility
import com.a.server.presentation.ui.FadeAnimatedContent
import com.a.server.presentation.ui.GenericExposedDropDownMenu
import com.a.server.presentation.ui.GenericExposedDropDownMenuItem
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.VisibilityDirection
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun TableListDialog(
    state: TableListState,
    onAction: (TableListAction) -> Unit
) {
    SimpleAlertDialog(
        visible = state.isDeleteTableDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete_table),
        confirmButton = {
            onAction(TableListAction.DismissDeleteTableDialog)
            onAction(TableListAction.DeleteTable)
        },
        dismissButton = {
            onAction(TableListAction.DismissDeleteTableDialog)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(Res.string.table_delete_confirm))
            SegmentedListItem(
                colors = ListItemDefaults.segmentedColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                shapes = ListItemDefaults.segmentedShapes(0, 1),
                leadingContent = { Icon(vectorResource(Res.drawable.table_24), null) },
                content = { Text(text = state.tableToDelete.table.name) }
            )
        }
    }

    SimpleAlertDialog(
        modifier = Modifier
            .fillMaxHeight(),
        visible = state.isUpsertTableDialogVisible,
        icon = Icons.Rounded.Add,
        title = stringResource(Res.string.add_table),
        confirmButton = {
            onAction(TableListAction.UpsertTable)
            onAction(TableListAction.DismissUpsertTableDialog)
        },
        dismissButton = {
            onAction(TableListAction.DismissUpsertTableDialog)
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            item("tableName") {
                TextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    value = state.tableToUpsert.table.name,
                    onValueChange = {
                        val action = TableListAction.TableNameTextField(it)
                        onAction(action)
                    },
                    label = { Text(text = stringResource(Res.string.table_name)) }
                )
            }
            item("spacerTableNameAndField") {
                Spacer(
                    modifier = Modifier
                        .height(15.dp)
                        .animateItem()
                )
            }
            itemsIndexed(
                items = state.tableToUpsert.fields,
                key = { _, fieldModel -> fieldModel.id }
            ) { index, fieldModel ->
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    shapes = ListItemDefaults.segmentedShapes(index, state.tableToUpsert.fields.size),
                    overlineContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FadeAnimatedContent(
                                targetState = fieldModel.role
                            ) { currentState ->
                                Text(
                                    color = when (currentState) {
                                        FieldRole.PRIMARY -> MaterialTheme.colorScheme.primary
                                        FieldRole.FOREIGN -> MaterialTheme.colorScheme.secondary
                                        FieldRole.REGULAR -> MaterialTheme.colorScheme.onSurface
                                    },
                                    text = currentState.name,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                            )
                            IconButton(
                                onClick = { onAction(TableListAction.FieldRoleToggle(fieldModel.id)) },
                                content = { Icon(Icons.Rounded.ChangeCircle, null) }
                            )
                            IconButton(
                                onClick = { onAction(TableListAction.RemoveField(fieldModel.id)) },
                                content = { Icon(Icons.Rounded.Remove, null) }
                            )
                        }
                    }
                ) {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GenericExposedDropDownMenu(
                                modifier = Modifier
                                    .weight(1f),
                                content = { expanded, showDropDown ->
                                    OutlinedTextField(
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        value = fieldModel.type.name,
                                        onValueChange = { },
                                        label = { Text(text = stringResource(Res.string.type)) },
                                        readOnly = true,
                                        trailingIcon = {
                                            val rotate by animateFloatAsState(
                                                targetValue = if (expanded) 180f else 0f
                                            )
                                            IconButton(
                                                onClick = { showDropDown() },
                                                content = {
                                                    Icon(
                                                        modifier = Modifier
                                                            .rotate(rotate),
                                                        imageVector = Icons.Rounded.ArrowDropDown,
                                                        contentDescription = null
                                                    )
                                                }
                                            )
                                        },
                                        singleLine = true
                                    )
                                },
                                items = DataType.entries,
                                itemContent = { item, dismissDropDown ->
                                    GenericExposedDropDownMenuItem(
                                        selected = fieldModel.type == item,
                                        onClick = {
                                            val action = TableListAction.FieldTypeTextField(
                                                id = fieldModel.id,
                                                newType = item
                                            )
                                            onAction(action)
                                            dismissDropDown()
                                        },
                                        text = item.name
                                    )
                                }
                            )
                            OutlinedTextField(
                                modifier = Modifier
                                    .weight(1f),
                                value = fieldModel.name,
                                onValueChange = {
                                    val action = TableListAction.FieldNameTextField(
                                        id = fieldModel.id,
                                        newName = it
                                    )
                                    onAction(action)
                                },
                                label = { Text(text = stringResource(Res.string.field_name)) },
                                singleLine = true
                            )
                        }
                        DirectionalAnimatedVisibility(
                            visible = fieldModel.role == FieldRole.FOREIGN,
                            direction = VisibilityDirection.Bottom
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(top = 15.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                GenericExposedDropDownMenu(
                                    modifier = Modifier
                                        .weight(1f),
                                    content = { expanded, showDropDown ->
                                        OutlinedTextField(
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            value = fieldModel.tableReference ?: "",
                                            onValueChange = { },
                                            label = {
                                                Text(
                                                    text = stringResource(Res.string.table_ref),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            readOnly = true,
                                            trailingIcon = {
                                                val rotate by animateFloatAsState(
                                                    targetValue = if (expanded) 180f else 0f
                                                )
                                                IconButton(
                                                    onClick = { if (state.tables.isNotEmpty()) showDropDown() },
                                                    content = {
                                                        Icon(
                                                            modifier = Modifier
                                                                .rotate(rotate),
                                                            imageVector = Icons.Rounded.ArrowDropDown,
                                                            contentDescription = null
                                                        )
                                                    }
                                                )
                                            },
                                            singleLine = true
                                        )
                                    },
                                    items = state.tables,
                                    itemContent = { item, dismissDropDown ->
                                        GenericExposedDropDownMenuItem(
                                            selected = fieldModel.tableReference == item.table.name,
                                            onClick = {
                                                val action = TableListAction.FieldTableReferenceTextField(
                                                    id = fieldModel.id,
                                                    tableWithFieldsModel = item,
                                                    newTable = item.table.name
                                                )
                                                onAction(action)
                                                dismissDropDown()
                                            },
                                            text = item.table.name
                                        )
                                    }
                                )
                                GenericExposedDropDownMenu(
                                    modifier = Modifier
                                        .weight(1f),
                                    content = { expanded, showDropDown ->
                                        OutlinedTextField(
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            value = fieldModel.columnReference ?: "",
                                            onValueChange = { },
                                            label = {
                                                Text(
                                                    text = stringResource(Res.string.column_ref),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            readOnly = true,
                                            trailingIcon = {
                                                val rotate by animateFloatAsState(
                                                    targetValue = if (expanded) 180f else 0f
                                                )
                                                IconButton(
                                                    onClick = { if (state.selectedTableFields.isNotEmpty()) showDropDown() },
                                                    content = {
                                                        Icon(
                                                            modifier = Modifier
                                                                .rotate(rotate),
                                                            imageVector = Icons.Rounded.ArrowDropDown,
                                                            contentDescription = null
                                                        )
                                                    }
                                                )
                                            },
                                            singleLine = true
                                        )
                                    },
                                    items = state.selectedTableFields,
                                    itemContent = { item, dismissDropDown ->
                                        GenericExposedDropDownMenuItem(
                                            selected = item == fieldModel.columnReference,
                                            onClick = {
                                                val action = TableListAction.FieldColumnReferenceTextField(
                                                    id = fieldModel.id,
                                                    newColumn = item
                                                )
                                                onAction(action)
                                                dismissDropDown()
                                            },
                                            text = item
                                        )
                                    }
                                )
                                GenericExposedDropDownMenu(
                                    modifier = Modifier
                                        .weight(1f),
                                    content = { expanded, showDropDown ->
                                        OutlinedTextField(
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            value = fieldModel.onDelete?.name ?: "",
                                            onValueChange = { },
                                            label = {
                                                Text(
                                                    text = stringResource(Res.string.on_delete),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            readOnly = true,
                                            trailingIcon = {
                                                val rotate by animateFloatAsState(
                                                    targetValue = if (expanded) 180f else 0f
                                                )
                                                IconButton(
                                                    onClick = { showDropDown() },
                                                    content = {
                                                        Icon(
                                                            modifier = Modifier
                                                                .rotate(rotate),
                                                            imageVector = Icons.Rounded.ArrowDropDown,
                                                            contentDescription = null
                                                        )
                                                    }
                                                )
                                            },
                                            singleLine = true
                                        )
                                    },
                                    items = Action.entries,
                                    itemContent = { item, dismissDropDown ->
                                        GenericExposedDropDownMenuItem(
                                            selected = item == fieldModel.onDelete,
                                            onClick = {
                                                val action = TableListAction.FieldOnDeleteTextField(
                                                    id = fieldModel.id,
                                                    newAction = item
                                                )
                                                onAction(action)
                                                dismissDropDown()
                                            },
                                            text = item.name
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
            item("spacerFieldAndAddField") {
                Spacer(
                    modifier = Modifier
                        .height(5.dp)
                        .animateItem()
                )
            }
            item("addField") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    FilledTonalButton(
                        onClick = { onAction(TableListAction.AddField) },
                        content = { Text(text = stringResource(Res.string.add_field)) }
                    )
                }
            }
        }
    }
}