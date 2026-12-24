package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.sqlite.MixedRowModel
import com.a.server.domain.model.sqlite.RowModel
import com.a.server.domain.model.sqlite.TableCompleteModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import kotlinx.coroutines.flow.Flow

interface DatabaseRepository {

    fun executeSql(query: String): Flow<Either<String, String>>
    fun getTables(): Flow<Either<String, List<TableWithFieldsModel>>>
    fun getTable(name: String): Flow<Either<String, TableCompleteModel>>
    fun upsertTable(tableWithFieldsModel: TableWithFieldsModel): Flow<Either<String, String>>
    fun deleteTable(tableNames: List<String>): Flow<Either<String, String>>
    fun getRow(tableName: String, rowId: String): Flow<Either<String, RowModel>>
    fun getRowsWithRelation(tableName: String): Flow<Either<String, List<MixedRowModel>>>
    fun upsertRow(tableName: String, rows: List<RowModel>): Flow<Either<String, String>>
    fun deleteRow(tableName: String, columnName: String, values: List<Any>): Flow<Either<String, String>>

}