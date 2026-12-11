package com.a.server.presentation.database.docs.component

import kotlinx.serialization.Serializable

@Serializable
data class RequestDataVisual(
    val tableName: String,
    val withRelation: String
)
