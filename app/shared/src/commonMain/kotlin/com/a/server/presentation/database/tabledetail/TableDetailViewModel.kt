package com.a.server.presentation.database.tabledetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.repository.DatabaseRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.util.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class TableDetailViewModel(
    @InjectedParam
    private val tableName: String,
    private val databaseRepository: DatabaseRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {
    private val _state = MutableStateFlow(TableDetailState())
    val state = _state.asStateFlow()

    init {
        getTable()
    }

    private fun getTable() {
        viewModelScope.launch {
            databaseRepository.getTable(
                name = tableName
            ).collect { either ->
                either.onRight { tableCompleteModel ->
                    _state.update { currentState ->
                        currentState.copy(
                            isTableCompleteLoading = false,
                            tableComplete = tableCompleteModel
                        )
                    }
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isTableCompleteLoading = false,
                            isTableCompleteError = message
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: TableDetailAction) {
        when (action) {
            TableDetailAction.DeleteTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(isDeleteTableDialogVisible = !currentState.isDeleteTableDialogVisible)
                }
            }
            TableDetailAction.DeleteTable -> {
                deleteTable()
            }
            is TableDetailAction.SelectRow -> {
                selectRow(rowModel = action.rowModel)
            }
            TableDetailAction.SelectAllRow -> {
                _state.update { currentState ->
                    currentState.copy(selectedRows = currentState.tableComplete?.rows ?: emptyList())
                }
            }
            TableDetailAction.UnselectAllRow -> {
                _state.update { currentState ->
                    currentState.copy(selectedRows = emptyList())
                }
            }
            TableDetailAction.DeleteRowDialog -> {
                _state.update { currentState ->
                    currentState.copy(isDeleteRowsDialogVisible = !currentState.isDeleteRowsDialogVisible)
                }
            }
            TableDetailAction.DeleteRow -> {
                deleteRow()
            }
            is TableDetailAction.ShowUpsertRowDialog -> {
                viewModelScope.launch {
                    databaseRepository.getRow(
                        tableName = tableName,
                        rowId = action.rowId
                    ).collect { either ->
                        either.onRight { rowModel ->
                            _state.update { currentState ->
                                currentState.copy(
                                    rowToUpsert = rowModel,
                                    isUpsertRowDialogVisible = true
                                )
                            }
                        }.onLeft { message ->
                            screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                        }
                    }
                }
            }
            TableDetailAction.DismissUpsertRowDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isUpsertRowDialogVisible = false,
                        rowToUpsert = null
                    )
                }
            }
            is TableDetailAction.CellValueTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        rowToUpsert = currentState.rowToUpsert?.copy(
                            cells = currentState.rowToUpsert.cells.map { cellModel ->
                                if (cellModel.columnName == action.cellName) {
                                    cellModel.copy(
                                        value = action.cellValue
                                    )
                                } else {
                                    cellModel
                                }
                            }
                        )
                    )
                }
            }
            TableDetailAction.UpsertRow -> {
                viewModelScope.launch {
                    databaseRepository.upsertRow(
                        tableName = tableName,
                        rows = listOfNotNull(_state.value.rowToUpsert)
                    ).collect { either ->
                        either.onRight { message ->
                            screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                        }.onLeft { message ->
                            screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                        }
                    }
                }
            }
        }
    }

    private fun deleteTable() {
        viewModelScope.launch {
            databaseRepository.deleteTable(
                tableNames = listOf(tableName)
            ).collect { either ->
                either.onRight {
                    screenEffect.sendEffect(NavigationEffect.NavigateBack)
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun selectRow(rowModel: RowModel) {
        val isAlreadySelected = rowModel in _state.value.selectedRows

        _state.update { currentState ->
            currentState.copy(
                selectedRows = if (isAlreadySelected) {
                    currentState.selectedRows - rowModel
                } else {
                    currentState.selectedRows + rowModel
                }
            )
        }
    }

    private fun deleteRow() {
        viewModelScope.launch {
            val tableComplete = _state.value.tableComplete ?: return@launch
            val tableName = tableComplete.tableWithFields.table.name

            val primaryColumn = tableComplete.tableWithFields.fields
                .firstOrNull { fieldModel -> fieldModel.role == FieldRole.PRIMARY }
                ?.name
                ?: return@launch

            databaseRepository.deleteRow(
                tableName = tableName,
                columnName = primaryColumn,
                values = _state.value.selectedRows,
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                    _state.update { currentState ->
                        currentState.copy(selectedRows = emptyList())
                    }
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }
}