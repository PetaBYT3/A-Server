package com.a.server.data.local.room.field

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import com.a.server.data.local.room.table.TableEntity
import com.a.server.domain.model.sqlite.Action
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.FieldRole

@Entity(
    tableName = "field",
    foreignKeys = [
        ForeignKey(
            entity = TableEntity::class,
            parentColumns = ["name"],
            childColumns = ["table_name"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FieldEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo("table_name")
    val tableName: String,
    val role: FieldRole,
    val name: String,
    val type: DataType,
    @ColumnInfo("table_reference")
    val tableReference: String? = null,
    @ColumnInfo("column_reference")
    val columnReference: String? = null,
    @ColumnInfo("on_delete")
    val onDelete: Action? = null
)