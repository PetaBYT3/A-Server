package com.a.server.domain.model.sqlite

data class CellModel(
    val columnName: String,
    val isPrimary: Boolean,
    val type: DataType,
    val value: String?
)
