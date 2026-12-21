package com.a.server.data.mapper

import com.a.server.core.util.toFormattedDateTime
import com.a.server.data.local.room.call.CallEntity
import com.a.server.domain.model.dashboard.CallModel
import kotlin.time.Clock

fun CallEntity.toModel(): CallModel {
    return CallModel(
        id = this.id,
        route = this.route,
        method = this.method,
        statusCode = this.statusCode,
        statusValue = this.statusValue,
        timeStamp = this.timeStamp.toFormattedDateTime()
    )
}

fun CallModel.toEntity(): CallEntity {
    return CallEntity(
        id = this.id,
        route = this.route,
        method = this.method,
        statusCode = this.statusCode,
        statusValue = this.statusValue,
        timeStamp = Clock.System.now().toEpochMilliseconds()
    )
}