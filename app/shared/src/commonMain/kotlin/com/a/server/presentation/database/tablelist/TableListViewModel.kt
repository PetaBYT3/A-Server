package com.a.server.presentation.database.tablelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.sqlite.Action
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldModel
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import com.a.server.domain.repository.DatabaseRepository
import com.a.server.navigation.NavigationEffect.ShowSnackBar
import com.a.server.presentation.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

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
                    searchTextField("")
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
            is TableListAction.SearchVisibility -> {
                _state.update { currentState ->
                    if (action.isVisible) {
                        currentState.copy(
                            isSearchVisible = true,
                        )
                    } else {
                        searchTextField("")
                        currentState.copy(
                            isSearchVisible = false
                        )
                    }
                }
            }
            is TableListAction.SearchTextField -> {
                searchTextField(action.newKey)
            }
            TableListAction.ShowUpsertTableDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        tableToUpsert = TableWithFieldsModel.createPrimaryState(),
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
                tableNameTextField(action.newName)
            }
            is TableListAction.FieldRoleToggle -> {
                primaryKeyToggle(action.id)
            }
            is TableListAction.FieldTypeTextField -> {
                fieldTypeTextField(action.id, action.newType)
            }
            is TableListAction.FieldNameTextField -> {
                fieldNameTextField(action.id, action.newName)
            }
            is TableListAction.FieldTableReferenceTextField -> {
                fieldTableReferenceTextField(action.id, action.tableWithFieldsModel, action.newTable)
            }
            is TableListAction.FieldColumnReferenceTextField -> {
                fieldColumnReferenceTextField(action.id, action.newColumn)
            }
            is TableListAction.FieldOnDeleteTextField -> {
                fieldOnDeleteTextField(action.id, action.newAction)
            }
            is TableListAction.RemoveField -> {
                removeField(action.id)
            }
            TableListAction.AddField -> {
                addField()
            }
            TableListAction.UpsertTable -> {
                upsertTable()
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
                deleteTable()
            }
        }
    }

    private fun searchTextField(key: String) {
        _state.update { currentState ->
            currentState.copy(
                searchKey = key,
                filteredTables = if (key.isBlank()) {
                    currentState.tables
                } else {
                    currentState.tables.filter { tableWithFieldsModel ->
                        tableWithFieldsModel.table.name.contains(other = key, ignoreCase = true)
                    }
                }
            )
        }
    }

    private fun tableNameTextField(newTable: String) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    table = currentState.tableToUpsert.table.copy(
                        name = newTable
                    )
                )
            )
        }
    }

    private fun primaryKeyToggle(id: String) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            val nextIndex = (FieldRole.entries.indexOf(fieldModel.role) + 1) % FieldRole.entries.size
                            fieldModel.copy(
                                role = FieldRole.entries[nextIndex]
                            )
                        } else {
                            fieldModel
                        }
                    }
                )
            )
        }
    }

    private fun fieldTypeTextField(id: String, newDataType: DataType) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            fieldModel.copy(
                                type = newDataType
                            )
                        } else {
                            fieldModel
                        }
                    }
                )
            )
        }
    }

    private fun fieldNameTextField(id: String, newName: String) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            fieldModel.copy(
                                name = newName
                            )
                        } else {
                            fieldModel
                        }
                    }
                )
            )
        }
    }

    private fun fieldTableReferenceTextField(
        id: String,
        tableWithFields: TableWithFieldsModel,
        newTable: String
    ) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            fieldModel.copy(
                                tableReference = newTable
                            )
                        } else {
                            fieldModel
                        }
                    }
                ),
                selectedTableFields = tableWithFields.fields.map { fieldModel ->
                    fieldModel.name
                }
            )
        }
    }

    private fun fieldColumnReferenceTextField(id: String, newColumn: String) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            fieldModel.copy(
                                columnReference = newColumn
                            )
                        } else {
                            fieldModel
                        }
                    }
                )
            )
        }
    }

    private fun fieldOnDeleteTextField(id: String, newAction: Action) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.map { fieldModel ->
                        if (fieldModel.id == id) {
                            fieldModel.copy(
                                onDelete = newAction
                            )
                        } else {
                            fieldModel
                        }
                    }
                )
            )
        }
    }

    private fun removeField(id: String) {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields.filterNot { fieldModel ->
                        fieldModel.id == id
                    }
                )
            )
        }
    }

    private fun addField() {
        _state.update { currentState ->
            currentState.copy(
                tableToUpsert = currentState.tableToUpsert.copy(
                    fields = currentState.tableToUpsert.fields + FieldModel.createInitialState()
                )
            )
        }
    }

    private fun upsertTable() {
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

    private fun deleteTable() {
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