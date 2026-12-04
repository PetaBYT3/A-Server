package com.a.server.data.local.sqlite

import com.a.server.domain.model.sqlite.FieldModel
import com.a.server.domain.model.sqlite.MixedRowModel
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import kotlinx.serialization.json.JsonObject

interface ServerDatabaseApi {
    suspend fun executeQuery(query: String)
    suspend fun createTable(tableName: String, fields: List<FieldModel>)
    suspend fun deleteTable(names: List<String>)
    suspend fun getRows(tableWithFields: TableWithFieldsModel): List<RowModel>
    suspend fun getRowsWithRelation(mainTable: TableWithFieldsModel, relationTable: List<TableWithFieldsModel>): List<MixedRowModel>
    suspend fun getRow(tableName: String, rowId: String, fields: List<FieldModel>): RowModel
    suspend fun upsertRow(tableName: String, rows: List<RowModel>)
    suspend fun deleteRow(tableName: String, columnName: String, rowIds: List<String>)

    suspend fun getDynamicRows(tableName: String): List<JsonObject>
}