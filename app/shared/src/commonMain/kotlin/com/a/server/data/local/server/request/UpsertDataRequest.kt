package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class UpsertDataRequest(
    val tableName: String,
    val data: List<JsonObject>
)
