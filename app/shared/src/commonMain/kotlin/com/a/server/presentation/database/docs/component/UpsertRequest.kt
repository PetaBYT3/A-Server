package com.a.server.presentation.database.docs.component

import kotlinx.serialization.Serializable

@Serializable
data class UpsertRequest(
    val tableName: String,
    val data: List<ExampleData>
)

@Serializable
data class ExampleData(
    val id: String,
    val name: String
)
