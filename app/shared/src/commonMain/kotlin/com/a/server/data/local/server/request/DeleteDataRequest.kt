package com.a.server.data.local.server.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeleteDataRequest(
    @SerialName("table_name")
    val tableName: String,
    @SerialName("column_name")
    val columnName: String,
    val values: List<String>
)
