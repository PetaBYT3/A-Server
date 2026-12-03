package com.a.server.domain.model.sqlite

import androidx.compose.ui.geometry.Offset

data class TableWithFieldsModel(
    val table: TableModel,
    val fields: List<FieldModel>
) {
    companion object {
        val EMPTY = TableWithFieldsModel(
            table = TableModel(
                name = "",
                position = Offset(0f, 0f)
            ),
            fields = emptyList()
        )
    }
}
