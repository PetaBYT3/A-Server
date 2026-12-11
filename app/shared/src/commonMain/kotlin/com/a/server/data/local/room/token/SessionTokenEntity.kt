package com.a.server.data.local.room.token

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import com.a.server.data.local.room.authentication.AuthenticationEntity
import ulid.ULID

@Entity(
    tableName = "refresh_token",
    foreignKeys = [
        ForeignKey(
            entity = AuthenticationEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SessionTokenEntity(
    @PrimaryKey
    val id: String = ULID.randomULID(),
    val userId: String,
    val tokenHash: String,
    val expiresAt: Long,
    val revokeAt: Long? = null,
    val createAt: Long
)
