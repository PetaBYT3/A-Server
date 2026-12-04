package com.a.server.presentation.database.tablelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import com.a.server.domain.repository.DatabaseRepository
import com.a.server.navigation.NavigationEffect.ShowSnackBar
import com.a.server.presentation.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import ulid.ULID

@KoinViewModel
class TableListViewModel(
    private val databaseRepository: DatabaseRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val _state = MutableStateFlow(TableListState())
    val state = _state.asStateFlow()

    init {
        getTables()
    }

    private fun getTables() {
        viewModelScope.launch {
            databaseRepository.getTables().collect { either ->
                either.onRight { tableModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            isTablesLoading = false,
                            tables = tableModels
                        )
                    }
                    searchKey(key = "")
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isTablesLoading = false,
                            isTablesError = message
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: TableListAction) {
        when (action) {
            is TableListAction.SearchKey -> {
                searchKey(key = action.newKey)
            }
            TableListAction.ShowUpsertTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = TableWithFieldsModel.EMPTY,
                        isUpsertTableDialogVisible = true
                    )
                }
            }
            TableListAction.DismissUpsertTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isUpsertTableDialogVisible = false
                    )
                }
            }
            is TableListAction.TableNameTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            table = currentState.tableToUpsert.table.copy(
                                name = action.newName
                            )
                        )
                    )
                }
            }
            is TableListAction.PrimaryKeyToggle -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields.map { fieldModel ->
                                fieldModel.copy(primary = action.id == fieldModel.id)
                            }
                        )
                    )
                }
            }
            is TableListAction.FieldNameTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields.map { fieldModel ->
                                if (fieldModel.id == action.id) {
                                    fieldModel.copy(
                                        name = action.newName
                                    )
                                } else {
                                    fieldModel
                                }
                            }
                        )
                    )
                }
            }
            is TableListAction.FieldTypeTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields.map { fieldModel ->
                                if (fieldModel.id == action.id) {
                                    fieldModel.copy(
                                        type = action.newType
                                    )
                                } else {
                                    fieldModel
                                }
                            }
                        )
                    )
                }
            }
            is TableListAction.FieldDefaultValueTextField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields.map { fieldModel ->
                                if (fieldModel.id == action.id) {
                                    fieldModel.copy(
                                        defaultValue = action.newDefaultValue
                                    )
                                } else {
                                    fieldModel
                                }
                            }
                        )
                    )
                }
            }
            is TableListAction.RemoveField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields.filterNot { fieldModel ->
                                fieldModel.id == action.id
                            }
                        )
                    )
                }
            }
            TableListAction.AddField -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = currentState.tableToUpsert.copy(
                            fields = currentState.tableToUpsert.fields + FieldModel(
                                id = ULID.randomULID(),
                                tableName = "",
                                name = "",
                                defaultValue = "",
                                primary = false,
                                type = DataType.TEXT
                            )
                        )
                    )
                }
            }
            TableListAction.UpsertTable -> {
                viewModelScope.launch {
                    databaseRepository.upsertTable(
                        tableWithFieldsModel = _state.value.tableToUpsert
                    ).collect { either ->
                        either.onRight { message ->
                            screenEffect.sendEffect(ShowSnackBar((message)))
                        }.onLeft { message ->
                            screenEffect.sendEffect(ShowSnackBar(message))
                        }
                    }
                }
            }
            is TableListAction.ShowDeleteTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToDelete = action.tableWithFieldsModel,
                        isDeleteTableDialogVisible = true
                    )
                }
            }
            TableListAction.DismissDeleteTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isDeleteTableDialogVisible = false
                    )
                }
            }
            TableListAction.DeleteTable -> {
                viewModelScope.launch {
                    databaseRepository.deleteTable(
                        tableNames = listOf(_state.value.tableToDelete.table.name)
                    ).collect { either ->
                        either.onRight { message ->
                            screenEffect.sendEffect(ShowSnackBar(message))
                        }.onLeft { message ->
                            screenEffect.sendEffect(ShowSnackBar(message))
                        }
                    }
                }
            }
        }
    }

    private fun searchKey(key: String) {
        val filteredTables = if (key.isBlank()) {
            _state.value.tables
        } else {
            _state.value.tables.filter { tableModel ->
                tableModel.table.name.contains(other = key, ignoreCase = true)
            }
        }
        _state.update { currentState ->
            currentState.copy(
                searchKey = key,
                filteredTables = filteredTables
            )
        }
    }
}