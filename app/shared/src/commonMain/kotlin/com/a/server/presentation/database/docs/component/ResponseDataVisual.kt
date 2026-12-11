package com.a.server.presentation.database.docs.component

import kotlinx.serialization.Serializable

@Serializable
data class ResponseDataVisual(
    val success: String,
    val message: String,
    val data: String
)