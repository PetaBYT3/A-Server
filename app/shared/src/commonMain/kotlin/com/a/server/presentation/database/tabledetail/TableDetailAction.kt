package com.a.server.presentation.database.tabledetail

import com.a.server.domain.model.sqlite.RowModel

sealed interface TableDetailAction {
    data class SelectRow(val rowModel: RowModel): TableDetailAction
    data object SelectAllRow: TableDetailAction
    data object UnselectAllRow: TableDetailAction
    data object DeleteRowDialog: TableDetailAction
    data object DeleteRow: TableDetailAction

    data object DeleteTableDialog: TableDetailAction
    data object DeleteTable: TableDetailAction

    data class ShowUpsertRowDialog(val rowId: String): TableDetailAction
    data object DismissUpsertRowDialog: TableDetailAction
    data class CellValueTextField(val cellName: String, val cellValue: String): TableDetailAction
    data object UpsertRow: TableDetailAction
}