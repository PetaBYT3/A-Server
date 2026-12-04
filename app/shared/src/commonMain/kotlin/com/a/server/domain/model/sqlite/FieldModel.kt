package com.a.server.domain.model.sqlite

data class FieldModel(
    val id: String,
    val tableName: String,
    val primary: Boolean,
    val name: String,
    val type: DataType,
    val tableReference: String?,
    val columnReference: String?,
    val onDelete: Action?
)
