package com.a.server.presentation.database.tablelist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.add_field
import aserver.app.shared.generated.resources.add_table
import aserver.app.shared.generated.resources.delete_table
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
import aserver.app.shared.generated.resources.foreign
import aserver.app.shared.generated.resources.name
import aserver.app.shared.generated.resources.primary
import aserver.app.shared.generated.resources.search
import aserver.app.shared.generated.resources.table_24
import aserver.app.shared.generated.resources.table_delete_confirm
import aserver.app.shared.generated.resources.table_name
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import com.a.server.navigation.NavigationKey
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.DirectionalAnimatedVisibility
import com.a.server.presentation.ui.GenericExposedDropDownMenu
import com.a.server.presentation.ui.GenericExposedDropDownMenuItem
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.SimpleAlertDialog
import com.a.server.presentation.ui.SimpleTextFieldSearchBar
import com.a.server.presentation.ui.VisibilityDirection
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

    SimpleAlertDialog(
        visible = state.isDeleteTableDialogVisible,
        icon = Icons.Rounded.Delete,
        title = stringResource(Res.string.delete_table),
        content = {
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
        },
        confirmButton = {
            onAction(TableListAction.DismissDeleteTableDialog)
            onAction(TableListAction.DeleteTable)
        },
        dismissButton = {
            onAction(TableListAction.DismissDeleteTableDialog)
        }
    )

    SimpleAlertDialog(
        modifier = Modifier
            .fillMaxHeight(0.95f),
        visible = state.isUpsertTableDialogVisible,
        icon = Icons.Rounded.Add,
        title = stringResource(Res.string.add_table),
        content = {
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
                    var isForeignKey by remember { mutableStateOf(false) }
                    SegmentedListItem(
                        modifier = Modifier
                            .animateItem(),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        shapes = ListItemDefaults.segmentedShapes(index, state.tableToUpsert.fields.size),
                        overlineContent = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalToggleButton(
                                    checked = fieldModel.primary,
                                    onCheckedChange = {
                                        val action = TableListAction.PrimaryKeyToggle(
                                            id = fieldModel.id
                                        )
                                        onAction(action)
                                    },
                                    content = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Key, null)
                                            Text(text = stringResource(Res.string.primary))
                                        }
                                    }
                                )
                                FilledTonalToggleButton(
                                    checked = isForeignKey,
                                    onCheckedChange = {
                                        isForeignKey = it
                                    },
                                    content = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Key, null)
                                            Text(text = stringResource(Res.string.foreign))
                                        }
                                    }
                                )
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                )
                                IconButton(
                                    onClick = { onAction(TableListAction.RemoveField(fieldModel.id)) },
                                    content = { Icon(Icons.Rounded.Remove, null) }
                                )
                            }
                        },
                        content = {
                            Column {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GenericExposedDropDownMenu(
                                        modifier = Modifier
                                            .width(125.dp),
                                        content = { expanded, showDropDown ->
                                            OutlinedTextField(
                                                modifier = Modifier
                                                    .fillMaxWidth(),
                                                value = fieldModel.type.name,
                                                onValueChange = { },
                                                label = { Text(text = "Type") },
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
                                                }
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
                                        label = { Text(text = stringResource(Res.string.name)) }
                                    )
                                }
                                DirectionalAnimatedVisibility(
                                    visible = isForeignKey,
                                    direction = VisibilityDirection.Bottom
                                ) {
                                    var selectedTable by remember { mutableStateOf<TableWithFieldsModel?>(null) }
                                    var selectedColumn by remember { mutableStateOf("") }
                                    Row(
                                        modifier = Modifier
                                            .padding(top = 15.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        GenericExposedDropDownMenu(
                                            modifier = Modifier
                                                .width(125.dp),
                                            content = { expanded, showDropDown ->
                                                OutlinedTextField(
                                                    modifier = Modifier
                                                        .fillMaxWidth(),
                                                    value = selectedTable?.table?.name ?: "",
                                                    onValueChange = { },
                                                    label = { Text(text = stringResource(Res.string.table_name)) },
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
                                                    }
                                                )
                                            },
                                            items = state.tables,
                                            itemContent = { item, dismissDropDown ->
                                                GenericExposedDropDownMenuItem(
                                                    selected = selectedTable == item,
                                                    onClick = {
                                                        selectedTable = item
                                                        selectedColumn = ""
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
                                                    value = selectedColumn,
                                                    onValueChange = { },
                                                    label = { Text(text = stringResource(Res.string.name)) },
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
                                                    }
                                                )
                                            },
                                            items = selectedTable?.fields ?: emptyList(),
                                            itemContent = { item, dismissDropDown ->
                                                GenericExposedDropDownMenuItem(
                                                    selected = selectedColumn == item.name,
                                                    onClick = {
                                                        selectedColumn = item.name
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
                    )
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
                            .fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        FilledTonalButton(
                            onClick = { onAction(TableListAction.AddField) },
                            content = { Text(text = stringResource(Res.string.add_field)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            onAction(TableListAction.UpsertTable)
            onAction(TableListAction.DismissUpsertTableDialog)
        },
        dismissButton = {
            onAction(TableListAction.DismissUpsertTableDialog)
        }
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
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 15.dp, end = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SimpleTextFieldSearchBar(
                modifier = Modifier
                    .weight(1f),
                placeholder = stringResource(Res.string.search),
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                query = state.searchKey,
                onQueryChange = { onAction(TableListAction.SearchKey(it)) }
            )
            FilledIconButton(
                onClick = { onAction(TableListAction.ShowUpsertTableDialog) },
                content = { Icon(Icons.Rounded.Add, null) }
            )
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
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.empty),
                        message = stringResource(Res.string.empty)
                    )
                }
                return@LazyColumn
            }
            itemsIndexed(
                items = state.filteredTables,
                key = { _, tableUi -> tableUi }
            ) { index, tableModel ->
                val targetNavigationKey = NavigationKey.TableDetailScreen(tableModel.table.name)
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
                            text = tableModel.table.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingContent = {
                        IconButton(
                            onClick = { onAction(TableListAction.ShowDeleteTableDialog(tableModel)) },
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