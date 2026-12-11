package com.a.server.data.local.server.response

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val success: Boolean,
    val message: String,
    val sessionToken: String
)
