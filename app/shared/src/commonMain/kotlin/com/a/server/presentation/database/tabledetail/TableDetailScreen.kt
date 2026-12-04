package com.a.server.presentation.database.tabledetail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
import aserver.app.shared.generated.resources.table_24
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldModel
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.RawCellModel
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableCompleteModel
import com.a.server.domain.model.sqlite.TableModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import com.a.server.navigation.NavigationState
import com.a.server.presentation.database.tabledetail.component.Cell
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.IconButtonGroupSplit
import com.a.server.presentation.ui.IconButtonGroupSplitDefaults
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.UniversalHorizontalScrollStateScrollbar
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TableDetailScreen(
    tableName: String,
    navigationState: NavigationState = koinInject(),
    viewModel: TableDetailViewModel = koinViewModel(
        parameters = {
            parametersOf(tableName)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        tableName = tableName,
        navigationState = navigationState,
        state = state,
        onAction = onAction
    )

    TableDetailDialog(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun Content(
    tableName: String,
    navigationState: NavigationState,
    state: TableDetailState,
    onAction: (TableDetailAction) -> Unit
) {
    val horizontalScrollState = rememberScrollState()
    val verticalListState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier
                    .height(48.5.dp)
                    .padding(start = 15.dp, end = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(vectorResource(Res.drawable.table_24), null)
                Spacer(
                    modifier = Modifier
                        .width(10.dp)
                )
                Text(
                    text = tableName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                IconButtonGroupSplit {
                    FilledTonalIconButton(
                        onClick = { onAction(TableDetailAction.ShowUpsertRowDialog("")) },
                        shape = IconButtonGroupSplitDefaults.LeadingShape,
                        content = { Icon(Icons.Rounded.Add, null) }
                    )
                    FilledTonalIconButton(
                        onClick = { onAction(TableDetailAction.DeleteRowDialog) },
                        shape = IconButtonGroupSplitDefaults.TrailingShape,
                        content = { Icon(Icons.Rounded.Remove, null) },
                        enabled = state.selectedRows.isNotEmpty()
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                state = verticalListState,
                contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                if (state.isTableCompleteLoading) {
                    item("isTableWithFieldsLoading") {
                        CenterContainedLoadingIndicator(
                            modifier = Modifier
                                .animateItem()
                        )
                    }
                    return@LazyColumn
                }
                if (state.isTableCompleteError != null) {
                    item("isTableWithFieldsError") {
                        MessageCard(
                            modifier = Modifier
                                .animateItem(),
                            icon = Icons.Rounded.Warning,
                            title = stringResource(Res.string.error),
                            message = state.isTableCompleteError
                        )
                    }
                    return@LazyColumn
                }
                if (state.tableComplete == null) {
                    item("isTableWithFieldsError") {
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
                item("tableFields") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .horizontalScroll(horizontalScrollState)
                            .animateItem(),
                        horizontalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        Cell(
                            modifier = Modifier
                                .fillMaxHeight(),
                            isField = true,
                            content = {
                                Checkbox(
                                    modifier = Modifier
                                        .height(25.dp),
                                    checked = state.tableComplete.rows.isNotEmpty() && state.tableComplete.rows.size == state.selectedRows.size,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            onAction(TableDetailAction.SelectAllRow)
                                        } else {
                                            onAction(TableDetailAction.UnselectAllRow)
                                        }
                                    }
                                )
                            }
                        )
                        state.tableComplete.tableWithFields.fields.fastForEach { fieldModel ->
                            Cell(
                                modifier = Modifier
                                    .width(175.dp)
                                    .fillMaxHeight()
                                    .animateItem(),
                                isField = true,
                                content = {
                                    Text(
                                        text = fieldModel.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
                itemsIndexed(
                    items = state.tableComplete.rows
                ) { index, rowModel ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .horizontalScroll(horizontalScrollState)
                            .animateItem(),
                        horizontalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        Cell(
                            modifier = Modifier
                                .fillMaxHeight(),
                            content = {
                                Checkbox(
                                    modifier = Modifier
                                        .height(25.dp),
                                    checked = rowModel in state.selectedRows,
                                    onCheckedChange = { onAction(TableDetailAction.SelectRow(rowModel)) }
                                )
                            }
                        )
                        rowModel.cells.fastForEach { cellModel ->
                            Cell(
                                modifier = Modifier
                                    .width(175.dp)
                                    .fillMaxHeight()
                                    .animateItem(),
                                onClick = {
                                    val action = TableDetailAction.ShowUpsertRowDialog(
                                        rowId = rowModel.cells[0].value ?: ""
                                    )
                                    onAction(action)
                                },
                                content = {
                                    Text(
                                        text = cellModel.value.toString(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        UniversalHorizontalScrollStateScrollbar(
            modifier = Modifier
                .padding(start = 15.dp, end = 15.dp)
                .align(Alignment.BottomCenter),
            scrollState = horizontalScrollState,
        )
    }
}

@Composable
@Preview
private fun Preview() {
    Content(
        tableName = "Table Name",
        navigationState = NavigationState(),
        state = TableDetailState(
            isTableCompleteLoading = false,
            tableComplete = TableCompleteModel(
                tableWithFields = TableWithFieldsModel(
                    table = TableModel("Preview Table", Offset(0f, 0f)),
                    fields = listOf(
                        FieldModel(
                            id = "",
                            tableName = "id",
                            role = FieldRole.PRIMARY,
                            name = "id",
                            type = DataType.TEXT,
                            tableReference = null,
                            columnReference = null,
                            onDelete = null
                        ),
                        FieldModel(
                            id = "",
                            tableName = "",
                            role = FieldRole.REGULAR,
                            name = "name",
                            type = DataType.TEXT,
                            tableReference = null,
                            columnReference = null,
                            onDelete = null
                        )
                    )
                ),
                rows = listOf(
                    RowModel(
                        cells = listOf(
                            RawCellModel(
                                role = FieldRole.PRIMARY,
                                columnName = "",
                                type = DataType.TEXT,
                                value = "1231K23M12"
                            ),
                            RawCellModel(
                                role = FieldRole.PRIMARY,
                                columnName = "",
                                type = DataType.TEXT,
                                value = "Alucard"
                            )
                        )
                    )
                )
            )
        ),
        onAction = {}
    )
}