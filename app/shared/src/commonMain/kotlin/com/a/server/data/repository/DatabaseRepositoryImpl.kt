package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.sqlite.ServerDatabaseApi
import com.a.server.data.mapper.toEntity
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.MixedRowModel
import com.a.server.domain.model.sqlite.RawCellModel
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableCompleteModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import com.a.server.domain.repository.DatabaseRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single
import ulid.ULID

@Single
class DatabaseRepositoryImpl(
    private val applicationDatabase: ApplicationDatabase,
    private val serverDatabaseApi: ServerDatabaseApi,
    private val settingsApi: SettingsApi
): DatabaseRepository {

    private val _triggerQuery = MutableSharedFlow<Unit>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    private suspend fun triggerQuery() {
        _triggerQuery.emit(Unit)
    }

    override fun executeSql(query: String): Flow<Either<String, String>> {
        return flow {
            if (query.isBlank()) {
                emit(Either.Left("Query cannot be blank"))
                return@flow
            }

            serverDatabaseApi.executeQuery(query)
            triggerQuery()
            increaseDatabaseOperations()
            emit(Either.Right("Query executed"))
        }.catchAndDispatch()
    }

    override fun getTables(): Flow<Either<String, List<TableWithFieldsModel>>> {
        return flow {
            applicationDatabase.tableDao.getList().collect { tableWithFieldsEntities ->
                val tableWithFieldsModels = tableWithFieldsEntities.map { it.toModel() }
                emit(Either.Right(tableWithFieldsModels))
            }
        }.catchAndDispatch()
    }

    override fun getTable(name: String): Flow<Either<String, TableCompleteModel>> {
        return flow<Either<String, TableCompleteModel>> {
            _triggerQuery.collect {
                val tableWithFieldsModel = applicationDatabase.tableDao.getSingle(name)
                    .filterNotNull()
                    .first()
                    .toModel()

                val tableCompleteModel = TableCompleteModel(
                    tableWithFields = tableWithFieldsModel,
                    rows = serverDatabaseApi.getRows(tableWithFieldsModel)
                )

                increaseDatabaseOperations()
                emit(Either.Right(tableCompleteModel))
            }
        }.catchAndDispatch()
    }

    override fun upsertTable(tableWithFieldsModel: TableWithFieldsModel): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            val hasPrimaryKey = tableWithFieldsModel.fields.any { fieldModel ->
                fieldModel.role == FieldRole.PRIMARY
            }

            if (!hasPrimaryKey) {
                emit(Either.Left("No primary key field set"))
                return@flow
            }

            applicationDatabase.tableDao.upsert(
                entity = tableWithFieldsModel.table.toEntity()
            )
            applicationDatabase.fieldDao.upsert(
                fieldEntities = tableWithFieldsModel.fields.map { fieldModel ->
                    fieldModel.copy(tableName = tableWithFieldsModel.table.name).toEntity()
                }
            )
            serverDatabaseApi.createTable(
                tableName = tableWithFieldsModel.table.name,
                fields = tableWithFieldsModel.fields
            )

            triggerQuery()
            increaseDatabaseOperations()
            emit(Either.Right("Table created"))
        }.catchAndDispatch()
    }

    override fun deleteTable(tableNames: List<String>): Flow<Either<String, String>> {
        return flow {
            applicationDatabase.tableDao.delete(
                names = tableNames
            )
            serverDatabaseApi.deleteTable(
                names = tableNames
            )

            triggerQuery()
            increaseDatabaseOperations()
            emit(Either.Right("Tables deleted"))
        }.catchAndDispatch()
    }

    override fun getRow(tableName: String, rowId: String): Flow<Either<String, RowModel>> {
        return flow<Either<String, RowModel>> {
            val tableModel = applicationDatabase.tableDao.getSingle(
                name = tableName
            ).filterNotNull().first().toModel()

            if (rowId.isNotBlank()) {
                val row = serverDatabaseApi.getRow(
                    tableName = tableName,
                    rowId = rowId,
                    fields = tableModel.fields
                )

                increaseDatabaseOperations()
                emit(Either.Right(row))
            } else {
                val row = RowModel(
                    cells = tableModel.fields.map { fieldModel ->
                        RawCellModel(
                            columnName = fieldModel.name,
                            role = fieldModel.role,
                            type = fieldModel.type,
                            value = ""
                        )
                    }
                )

                increaseDatabaseOperations()
                emit(Either.Right(row))
            }
        }.catchAndDispatch()
    }

    override fun getRowsWithRelation(
        tableName: String
    ): Flow<Either<String, List<MixedRowModel>>> {
        return flow {
            val mainTable = applicationDatabase.tableDao.getSingle(
                name = tableName
            ).first()?.toModel()

            if (mainTable == null) {
                emit(Either.Left("Table not found"))
                return@flow
            }

            val referencedTableNames = mainTable.fields
                .asSequence()
                .filter { it.role == FieldRole.FOREIGN }
                .mapNotNull { it.tableReference?.takeIf { ref -> ref.isNotBlank() } }
                .distinct()
                .toList()

            val relationTable = referencedTableNames.mapNotNull { refName ->
                applicationDatabase.tableDao.getSingle(name = refName).first()?.toModel()
            }

            val mixedRowModel = serverDatabaseApi.getRowsWithRelation(
                mainTable = mainTable,
                relationTable = relationTable
            )

            increaseDatabaseOperations()
            emit(Either.Right(mixedRowModel))
        }.catchAndDispatch()
    }

    override fun upsertRow(tableName: String, rows: List<RowModel>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            serverDatabaseApi.upsertRow(
                tableName = tableName,
                rows = rows.map { rowModel ->
                    val validatedCellKey = rowModel.cells.map { cellModel ->
                        if (cellModel.role == FieldRole.PRIMARY) {
                            cellModel.copy(
                                value = if (cellModel.value.isNullOrBlank()) {
                                    ULID.randomULID()
                                } else {
                                    cellModel.value
                                }
                            )
                        } else {
                            cellModel
                        }
                    }

                    RowModel(
                        cells = validatedCellKey
                    )
                }
            )

            triggerQuery()
            increaseDatabaseOperations()
            emit(Either.Right("Row upserted"))
        }.catchAndDispatch()
    }

    override fun deleteRow(
        tableName: String,
        columnName: String,
        values: List<Any>
    ): Flow<Either<String, String>> {
        return flow {
            val rowIds = mutableListOf<String>()

            values.forEach { value ->
                when (value) {
                    is String -> {
                        if (value.isNotBlank()) {
                            rowIds.add(value)
                        }
                    }
                    is RowModel -> {
                        val cellValue = value.cells.firstOrNull { it.columnName == columnName }?.value

                        if (cellValue.isNullOrBlank()) {
                            emit(Either.Left("Primary key value not found in RowModel"))
                            return@flow
                        }

                        rowIds.add(cellValue)
                    }
                    else -> {
                        emit(Either.Left("Mismatch type: ${value::class.simpleName}"))
                        return@flow
                    }
                }
            }

            serverDatabaseApi.deleteRow(
                tableName = tableName,
                columnName = columnName,
                rowIds = rowIds
            )


            triggerQuery()
            increaseDatabaseOperations()
            emit(Either.Right("Row Deleted"))
        }.catchAndDispatch()
    }

    private suspend fun increaseDatabaseOperations() {
        settingsApi.setDatabaseOperation(settingsApi.databaseOperation.first() + 1)
    }
}