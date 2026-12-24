package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class RunSqlRequest(
    val query: String
)