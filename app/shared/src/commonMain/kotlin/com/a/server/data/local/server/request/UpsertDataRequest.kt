package com.a.server.data.local.server.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class UpsertDataRequest(
    @SerialName("table_name")
    val tableName: String,
    val data: List<JsonObject>
)
