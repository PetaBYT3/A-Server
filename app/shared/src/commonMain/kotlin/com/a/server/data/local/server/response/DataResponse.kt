package com.a.server.data.local.server.response

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class DataResponse(
    val success: Boolean,
    val message: String,
    val data: List<JsonObject> = emptyList()
)