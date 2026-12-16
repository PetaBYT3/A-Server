package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class GetDataRequest(
    val tableName: String,
    val withRelation: Boolean = false
)
