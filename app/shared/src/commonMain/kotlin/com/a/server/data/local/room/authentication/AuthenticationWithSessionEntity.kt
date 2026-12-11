package com.a.server.data.local.room.authentication

import androidx.room3.Embedded
import androidx.room3.Relation
import com.a.server.data.local.room.token.SessionTokenEntity

data class AuthenticationWithSessionEntity(
    @Embedded
    val authentication: AuthenticationEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["userId"]
    )
    val sessions: List<SessionTokenEntity> = emptyList()
)
