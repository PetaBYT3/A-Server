package com.a.server.presentation.database.tabledetail

import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableCompleteModel

data class TableDetailState(
    val isTableCompleteLoading: Boolean = true,
    val isTableCompleteError: String? = null,
    val tableComplete: TableCompleteModel? = null,

    val isDeleteTableDialogVisible: Boolean = false,

    val isDeleteRowsDialogVisible: Boolean = false,
    val selectedRows: List<RowModel> = emptyList(),

    val isUpsertRowDialogVisible: Boolean = false,
    val rowToUpsert: RowModel? = null
)
