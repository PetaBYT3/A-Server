package com.a.server.data.local.room.call

import androidx.room3.Entity
import ulid.ULID

@Entity(
    tableName = "call"
)
data class CallEntity(
    val id: String = ULID.randomULID(),
    val route: String,
    val method: String,
    val timeStamp: Long
)
