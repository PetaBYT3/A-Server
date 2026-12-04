package com.a.server.domain.model.sqlite

import androidx.compose.ui.geometry.Offset
import ulid.ULID

data class TableWithFieldsModel(
    val table: TableModel,
    val fields: List<FieldModel>
) {
    companion object {

        fun createPrimaryState(): TableWithFieldsModel {
            return TableWithFieldsModel(
                table = TableModel(
                    name = "",
                    position = Offset(0f, 0f)
                ),
                fields = listOf(
                    FieldModel(
                        id = ULID.randomULID(),
                        tableName = "",
                        role = FieldRole.PRIMARY,
                        name = "",
                        type = DataType.TEXT,
                        tableReference = null,
                        columnReference = null,
                        onDelete = null
                    )
                )
            )
        }

        fun createRegularState(): TableWithFieldsModel {
            return TableWithFieldsModel(
                table = TableModel(
                    name = "",
                    position = Offset(0f, 0f)
                ),
                fields = listOf(
                    FieldModel(
                        id = ULID.randomULID(),
                        tableName = "",
                        role = FieldRole.REGULAR,
                        name = "",
                        type = DataType.TEXT,
                        tableReference = null,
                        columnReference = null,
                        onDelete = null
                    )
                )
            )
        }
    }
}
