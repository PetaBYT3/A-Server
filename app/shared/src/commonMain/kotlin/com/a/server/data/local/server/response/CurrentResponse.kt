package com.a.server.data.local.server.response

import kotlinx.serialization.Serializable

@Serializable
data class CurrentResponse(
    val success: Boolean,
    val message: String,
    val id: String?,
    val email: String?
)
