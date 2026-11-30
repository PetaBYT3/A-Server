package com.a.server.data.mapper

import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.core.util.toFormattedDate
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.local.server.authentication.AuthenticationRequest
import com.a.server.domain.model.authentication.AuthenticationModel
import ulid.ULID
import kotlin.time.Clock


fun AuthenticationEntity.toModel(): AuthenticationModel {
    return AuthenticationModel(
        id = this.id,
        email = this.email,
        password = this.password,
        createdAt = this.createdAt.toFormattedDate()
    )
}

fun AuthenticationRequest.toEntity(): AuthenticationEntity {
    val encryptedPassword = BCrypt
        .withDefaults()
        .hashToString(12, this.password.toCharArray())

    return AuthenticationEntity(
        id = ULID.randomULID(),
        email = this.email,
        password = encryptedPassword,
        createdAt = Clock.System.now().toEpochMilliseconds()
    )
}