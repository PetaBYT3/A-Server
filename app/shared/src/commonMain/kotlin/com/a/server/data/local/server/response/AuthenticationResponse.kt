package com.a.server.data.local.server.response

import kotlinx.serialization.Serializable

@Serializable
data class AuthenticationResponse(
    val success: Boolean,
    val message: String,
    val token: String?
)
