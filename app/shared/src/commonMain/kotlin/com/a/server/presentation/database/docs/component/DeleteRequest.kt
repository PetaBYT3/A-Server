package com.a.server.presentation.database.docs.component

import kotlinx.serialization.Serializable

@Serializable
data class DeleteRequest(
    val tableName: String,
    val columnName: String,
    val values: List<String>
)
