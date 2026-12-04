package com.a.server.data.local.sqlite

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.execSQL
import com.a.server.data.local.platform.DirectoryApi
import com.a.server.domain.model.sqlite.CellType
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldModel
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.MixedRowModel
import com.a.server.domain.model.sqlite.ObjectCellModel
import com.a.server.domain.model.sqlite.RawCellModel
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.koin.core.annotation.Single

@Single
class ServerDatabaseApiImpl(
    private val directoryApi: DirectoryApi,
    private val sqLiteDriver: SQLiteDriver
): ServerDatabaseApi {

    override suspend fun executeQuery(query: String) {
        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.prepare(query).use { statement ->
                statement.step()
            }
        }
    }

    override suspend fun createTable(
        tableName: String,
        fields: List<FieldModel>
    ) {
        val columnDefinitions = fields.map { field ->
            val baseDef = "`${field.name}` ${field.type.name}"
            if (field.role == FieldRole.PRIMARY) "$baseDef PRIMARY KEY" else baseDef
        }

        val foreignKeyDefinitions = fields.filter { fieldModel ->
            fieldModel.role == FieldRole.FOREIGN &&
            !fieldModel.tableReference.isNullOrBlank() &&
            !fieldModel.columnReference.isNullOrBlank()
        }.map { fieldModel ->
            val onDeleteClause = fieldModel.onDelete
                ?.let { " ON DELETE ${it.raw}" }
                .orEmpty()

            "FOREIGN KEY (`${fieldModel.name}`) REFERENCES `${fieldModel.tableReference}`(`${fieldModel.columnReference}`)$onDeleteClause"
        }

        val columnsDef = (columnDefinitions + foreignKeyDefinitions)
            .filter { it.isNotEmpty() }
            .joinToString(", ")

        val sql = """
            CREATE TABLE IF NOT EXISTS `$tableName` ($columnsDef)
        """.trimIndent()

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.execSQL("PRAGMA foreign_keys = ON;")
            connection.prepare(sql).use { statement ->
                statement.step()
            }
        }
    }

    override suspend fun deleteTable(names: List<String>) {
        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            names.forEach { tableName ->
                val sql = "DROP TABLE IF EXISTS `$tableName`"
                connection.prepare(sql).use { statement ->
                    statement.step()
                }
            }
        }
    }

    override suspend fun getRows(
        tableWithFields: TableWithFieldsModel
    ): List<RowModel> {
        val columnNames = tableWithFields.fields.joinToString(", ") { "`${it.name}`" }
        val sql = "SELECT $columnNames FROM `${tableWithFields.table.name}`"
        val rowList = mutableListOf<RowModel>()

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.prepare(sql).use { statement ->
                while (statement.step()) {
                    val cellList = mutableListOf<RawCellModel>()

                    tableWithFields.fields.forEachIndexed { index, field ->
                        val cell = RawCellModel(
                            role = field.role,
                            columnName = field.name,
                            type = field.type,
                            value = getValueAsString(statement, index, field.type)
                        )
                        cellList.add(cell)
                    }
                    rowList.add(RowModel(cellList))
                }
            }
        }
        return rowList
    }

    override suspend fun getRowsWithRelation(
        mainTable: TableWithFieldsModel,
        relationTable: List<TableWithFieldsModel>
    ): List<MixedRowModel> {
        if (mainTable.fields.isEmpty()) return emptyList()

        val relationTableMap: Map<String, TableWithFieldsModel> = relationTable.associateBy { it.table.name }
        val relationLookupMap = mutableMapOf<String, Map<String, RowModel>>()
        val rowList = mutableListOf<MixedRowModel>()

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            val foreignFields = mainTable.fields.filter { field ->
                field.role == FieldRole.FOREIGN &&
                        !field.tableReference.isNullOrBlank() &&
                        !field.columnReference.isNullOrBlank()
            }

            for (fkField in foreignFields) {
                val refTableName = fkField.tableReference ?: continue
                val refColumnName = fkField.columnReference ?: continue
                if (relationLookupMap.containsKey(refTableName)) continue

                val refTableMeta = relationTableMap[refTableName] ?: continue
                if (refTableMeta.fields.isEmpty()) continue

                val refColumns = refTableMeta.fields.joinToString(", ") { "`${it.name}`" }
                val refSql = "SELECT $refColumns FROM `$refTableName`"
                val lookupByKey = mutableMapOf<String, RowModel>()

                connection.prepare(refSql).use { refStatement ->
                    while (refStatement.step()) {
                        val refCells = refTableMeta.fields.mapIndexed { idx, refField ->
                            RawCellModel(
                                columnName = refField.name,
                                role = refField.role,
                                type = refField.type,
                                value = getValueAsString(refStatement, idx, refField.type)
                            )
                        }
                        val refRow = RowModel(refCells)
                        val keyVal = refCells.firstOrNull { it.columnName == refColumnName }?.value
                        if (keyVal != null) {
                            lookupByKey[keyVal] = refRow
                        }
                    }
                }

                relationLookupMap[refTableName] = lookupByKey
            }

            val mainColumns = mainTable.fields.joinToString(", ") { "`${it.name}`" }
            val mainSql = "SELECT $mainColumns FROM `${mainTable.table.name}`"

            connection.prepare(mainSql).use { statement ->
                while (statement.step()) {
                    val mixedCells = mainTable.fields.mapIndexed { index, field ->
                        val rawValue = getValueAsString(statement, index, field.type)
                        val isForeignWithRelation = field.role == FieldRole.FOREIGN &&
                                !field.tableReference.isNullOrBlank()

                        if (isForeignWithRelation) {
                            val relatedRow = rawValue?.let { key ->
                                relationLookupMap[field.tableReference]?.get(key)
                            }
                            CellType.Object(
                                cell = ObjectCellModel(
                                    columnName = field.name,
                                    role = field.role,
                                    type = field.type,
                                    value = relatedRow
                                )
                            )
                        } else {
                            CellType.Raw(
                                cell = RawCellModel(
                                    columnName = field.name,
                                    role = field.role,
                                    type = field.type,
                                    value = rawValue
                                )
                            )
                        }
                    }
                    rowList.add(MixedRowModel(cells = mixedCells))
                }
            }
        }

        return rowList
    }

    override suspend fun getRow(
        tableName: String,
        rowId: String,
        fields: List<FieldModel>
    ): RowModel {
        val primaryField = fields.find { it.role == FieldRole.PRIMARY } ?: fields.firstOrNull()
        val primaryColumnName = primaryField?.name ?: "id"

        val sql = "SELECT * FROM `$tableName` WHERE `$primaryColumnName` = ?"
        val cellList = mutableListOf<RawCellModel>()

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.prepare(sql).use { statement ->
                statement.bindText(1, rowId)

                if (statement.step()) {
                    fields.forEachIndexed { index, field ->
                        val cell = RawCellModel(
                            role = field.role,
                            columnName = field.name,
                            type = field.type,
                            value = getValueAsString(statement, index, field.type)
                        )
                        cellList.add(cell)
                    }
                }
            }
        }
        return RowModel(
            cells = cellList
        )
    }

    override suspend fun deleteRow(tableName: String, columnName: String, rowIds: List<String>) {
        if (rowIds.isEmpty()) return

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            val sql = "DELETE FROM `$tableName` WHERE `$columnName` = ?"

            connection.prepare(sql).use { statement ->
                rowIds.forEach { rowId ->
                    statement.bindText(1, rowId)
                    statement.step()
                    statement.reset()
                }
            }
        }
    }

    override suspend fun upsertRow(
        tableName: String,
        rows: List<RowModel>
    ) {
        if (rows.isEmpty()) return

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.execSQL("BEGIN TRANSACTION")
            try {
                val groupedByColumns = rows
                    .filter { it.cells.isNotEmpty() }
                    .groupBy { row -> row.cells.map { it.columnName } }

                groupedByColumns.forEach { (columnNames, matchingRows) ->
                    val columns = columnNames.joinToString(", ") { "`$it`" }
                    val placeholders = columnNames.joinToString(", ") { "?" }
                    val sql = "INSERT OR REPLACE INTO `$tableName` ($columns) VALUES ($placeholders)"

                    connection.prepare(sql).use { statement ->
                        matchingRows.forEach { row ->
                            row.cells.forEachIndexed { index, cell ->
                                val bindIndex = index + 1
                                when (cell.type) {
                                    DataType.INTEGER -> {
                                        val longVal = cell.value?.toLongOrNull()
                                        if (longVal != null) {
                                            statement.bindLong(bindIndex, longVal)
                                        } else {
                                            statement.bindNull(bindIndex)
                                        }
                                    }
                                    DataType.REAL -> {
                                        val doubleVal = cell.value?.toDoubleOrNull()
                                        if (doubleVal != null) {
                                            statement.bindDouble(bindIndex, doubleVal)
                                        } else {
                                            statement.bindNull(bindIndex)
                                        }
                                    }
                                    else -> {
                                        if (cell.value != null) {
                                            statement.bindText(bindIndex, cell.value)
                                        } else {
                                            statement.bindNull(bindIndex)
                                        }
                                    }
                                }
                            }

                            statement.step()
                            statement.reset()
                            statement.clearBindings()
                        }
                    }
                }

                connection.execSQL("COMMIT")
            } catch (e: Exception) {
                connection.execSQL("ROLLBACK")
                throw e
            }
        }
    }

    override suspend fun getDynamicRows(tableName: String): List<JsonObject> {
        require(tableName.matches(Regex("^[a-zA-Z_][a-zA-Z0-9_]*$"))) {
            "Table unavailable"
        }

        val sql = "SELECT * FROM `$tableName`"
        val resultList = mutableListOf<JsonObject>()

        sqLiteDriver.open(directoryApi.getServerDatabasePath()).use { connection ->
            connection.prepare(sql).use { statement ->
                val columnCount = statement.getColumnCount()
                val columnNames = (0 until columnCount).map { index ->
                    statement.getColumnName(index)
                }

                while (statement.step()) {
                    val rowMap = mutableMapOf<String, JsonElement>()

                    for (index in 0 until columnCount) {
                        val columnName = columnNames[index]
                        rowMap[columnName] = statement.getJsonElement(index)
                    }
                    resultList.add(JsonObject(rowMap))
                }
            }
        }

        return resultList
    }

    private fun SQLiteStatement.getJsonElement(index: Int): JsonElement {
        if (isNull(index)) return JsonNull

        return when (getColumnType(index)) {
            1 -> JsonPrimitive(getLong(index))
            2 -> JsonPrimitive(getDouble(index))
            3 -> JsonPrimitive(getText(index))
            4 -> JsonPrimitive(getBlob(index).decodeToString())
            else -> JsonNull
        }
    }

    private fun getValueAsString(
        statement: SQLiteStatement,
        index: Int,
        type: DataType
    ): String? {
        if (statement.isNull(index)) return null

        return when (type) {
            DataType.TEXT -> statement.getText(index)
            DataType.INTEGER -> statement.getLong(index).toString()
            DataType.REAL -> statement.getDouble(index).toString()
            else -> statement.getText(index)
        }
    }

}