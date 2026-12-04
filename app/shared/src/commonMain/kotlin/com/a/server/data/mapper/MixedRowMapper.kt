package com.a.server.data.mapper

import com.a.server.domain.model.sqlite.CellType
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.MixedRowModel
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

fun MixedRowModel.toJsonObject(): JsonObject {
    return buildJsonObject {
        this@toJsonObject.cells.forEach { cellType ->
            when (cellType) {
                is CellType.Raw -> {
                    val rawCell = cellType.cell ?: return@forEach
                    val rawValue = rawCell.value
                    val jsonElement: JsonElement = if (rawValue != null) {
                        when (rawCell.type) {
                            DataType.INTEGER -> {
                                rawValue.toLongOrNull()?.let { value ->
                                    JsonPrimitive(value)
                                } ?: JsonPrimitive(rawValue)
                            }
                            DataType.REAL -> {
                                rawValue.toDoubleOrNull()?.let { value ->
                                    JsonPrimitive(value)
                                } ?: JsonPrimitive(rawValue)
                            }
                            else -> JsonPrimitive(rawValue)
                        }
                    } else {
                        JsonNull
                    }
                    put(rawCell.columnName, jsonElement)
                }

                is CellType.Object -> {
                    val objCell = cellType.cell ?: return@forEach
                    val jsonElement: JsonElement = objCell.value?.toJsonObject() ?: JsonNull
                    put(objCell.columnName, jsonElement)
                }
            }
        }
    }
}