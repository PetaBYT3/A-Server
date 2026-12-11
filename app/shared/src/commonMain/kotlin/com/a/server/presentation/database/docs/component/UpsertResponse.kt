package com.a.server.presentation.database.docs.component

import kotlinx.serialization.Serializable

@Serializable
data class UpsertResponse(
    val success: String,
    val message: String
)
