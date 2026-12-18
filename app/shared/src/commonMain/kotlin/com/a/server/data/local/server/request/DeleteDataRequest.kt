package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class DeleteDataRequest(
    val tableName: String,
    val columnName: String,
    val values: List<String>
)
