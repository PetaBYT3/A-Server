package com.a.server.domain.model.sqlite

data class RawCellModel(
    val columnName: String,
    val role: FieldRole,
    val type: DataType,
    val value: String?
)
