package com.a.server.data.mapper

import com.a.server.domain.model.sqlite.DataType
import com.a.server.data.local.room.table.TableWithFieldsEntity
import com.a.server.domain.model.sqlite.CellModel
import com.a.server.domain.model.sqlite.RowModel
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import javax.swing.UIManager.put

fun RowModel.toJsonObject(): JsonObject {
    return buildJsonObject {
        this@toJsonObject.cells.forEach { cellModel ->
            val jsonElement = if (cellModel.value != null) {
                when (cellModel.type) {
                    DataType.INTEGER -> {
                       cellModel.value.toLongOrNull()?.let { JsonPrimitive(it) }
                    }
                    DataType.REAL -> {
                        cellModel.value.toDoubleOrNull()?.let { JsonPrimitive(it) }
                    }
                    else -> JsonPrimitive(cellModel.value)
                }
            } else JsonNull

            put(cellModel.columnName, jsonElement)
        }
    }
}

fun JsonObject.toRowModel(
    table: TableWithFieldsEntity
): RowModel {
    return RowModel(
        cells = table.fields.map { fieldEntity ->
            val element = this[fieldEntity.name]
            val primitive = element as? JsonPrimitive

            val value = if (element == null || element is JsonNull || primitive == null) {
                null
            } else {
                primitive.content.takeIf { it.isNotBlank() }
            }

            CellModel(
                columnName = fieldEntity.name,
                isPrimary = fieldEntity.primary,
                type = fieldEntity.type,
                value = value
            )
        }
    )
}