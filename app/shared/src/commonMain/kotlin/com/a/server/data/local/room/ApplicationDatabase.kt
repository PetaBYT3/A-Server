package com.a.server.data.local.room

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.a.server.data.local.room.authentication.AuthenticationDao
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.local.room.field.FieldDao
import com.a.server.data.local.room.field.FieldEntity
import com.a.server.data.local.room.storage.FolderDao
import com.a.server.data.local.room.storage.FolderEntity
import com.a.server.data.local.room.table.TableDao
import com.a.server.data.local.room.table.TableEntity
import com.a.server.data.local.room.token.RefreshTokenDao
import com.a.server.data.local.room.token.RefreshTokenEntity

@Database(
    entities = [
        AuthenticationEntity::class,
        RefreshTokenEntity::class,
        TableEntity::class,
        FieldEntity::class,
        FolderEntity::class
    ],
    version = 11,
    exportSchema = false
)
@ColumnTypeConverters(
    value = [
        RoomConverters::class
    ]
)
abstract class ApplicationDatabase: RoomDatabase() {

    abstract val authenticationDao: AuthenticationDao
    abstract val refreshTokenDao: RefreshTokenDao
    abstract val tableDao: TableDao
    abstract val fieldDao: FieldDao
    abstract val folderDao: FolderDao

}