package com.a.server.data.mapper

import com.a.server.core.util.toFormattedDate
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.domain.model.authentication.AuthenticationModel


fun AuthenticationEntity.toModel(): AuthenticationModel {
    return AuthenticationModel(
        id = this.id,
        email = this.email,
        password = this.password,
        createdAt = this.createdAt.toFormattedDate()
    )
}