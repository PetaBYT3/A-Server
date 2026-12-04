package com.a.server.domain.model.sqlite

import ulid.ULID

data class FieldModel(
    val id: String,
    val tableName: String,
    val role: FieldRole,
    val name: String,
    val type: DataType,
    val tableReference: String?,
    val columnReference: String?,
    val onDelete: Action?
) {
    companion object {

        fun createInitialState(): FieldModel {
            return FieldModel(
                id = ULID.randomULID(),
                tableName = "",
                role = FieldRole.REGULAR,
                name = "",
                type = DataType.TEXT,
                tableReference = null,
                columnReference = null,
                onDelete = null
            )
        }

    }
}
