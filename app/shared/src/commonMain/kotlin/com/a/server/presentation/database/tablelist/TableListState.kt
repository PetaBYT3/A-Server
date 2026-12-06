package com.a.server.presentation.database.tablelist

import com.a.server.domain.model.sqlite.TableWithFieldsModel

data class TableListState(
    val isSearchVisible: Boolean = false,
    val searchKey: String = "",

    val isUpsertTableDialogVisible: Boolean = false,
    val tableToUpsert: TableWithFieldsModel = TableWithFieldsModel.createPrimaryState(),
    val selectedTableFields: List<String> = emptyList(),

    val isDeleteTableDialogVisible: Boolean = false,
    val tableToDelete: TableWithFieldsModel = TableWithFieldsModel.createRegularState(),

    val isTablesLoading: Boolean = true,
    val isTablesError: String? = null,
    val tables: List<TableWithFieldsModel> = emptyList(),
    val filteredTables: List<TableWithFieldsModel> = emptyList(),
)
