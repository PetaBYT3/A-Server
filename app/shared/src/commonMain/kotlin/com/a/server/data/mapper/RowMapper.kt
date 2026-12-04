package com.a.server.data.mapper

import com.a.server.data.local.room.table.TableWithFieldsEntity
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.RawCellModel
import com.a.server.domain.model.sqlite.RowModel
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

fun RowModel.toJsonObject(): JsonObject {
    return buildJsonObject {
        this@toJsonObject.cells.forEach { cellModel ->
            val jsonElement: JsonElement = if (cellModel.value != null) {
                when (cellModel.type) {
                    DataType.INTEGER -> {
                        cellModel.value.toLongOrNull()?.let { value ->
                            JsonPrimitive(value)
                        } ?: JsonPrimitive(cellModel.value)
                    }
                    DataType.REAL -> {
                        cellModel.value.toDoubleOrNull()?.let { value ->
                            JsonPrimitive(value)
                        } ?: JsonPrimitive(cellModel.value)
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

            RawCellModel(
                columnName = fieldEntity.name,
                role = fieldEntity.role,
                type = fieldEntity.type,
                value = value
            )
        }
    )
}