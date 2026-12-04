package com.a.server.domain.model.sqlite

data class ObjectCellModel(
    val columnName: String,
    val role: FieldRole,
    val type: DataType,
    val value: RowModel?
)