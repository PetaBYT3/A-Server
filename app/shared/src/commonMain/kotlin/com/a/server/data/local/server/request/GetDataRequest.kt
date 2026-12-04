package com.a.server.data.local.server.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetDataRequest(
    @SerialName("table_name")
    val tableName: String,
    @SerialName("with_relation")
    val withRelation: Boolean = false
)
