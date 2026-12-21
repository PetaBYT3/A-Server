package com.a.server.data.local.room.call

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ulid.ULID

@Entity(
    tableName = "call"
)
data class CallEntity(
    @PrimaryKey
    val id: String = ULID.randomULID(),
    val route: String,
    val method: String,
    val statusCode: String,
    val statusValue: String,
    val timeStamp: Long
)
