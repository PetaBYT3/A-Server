package com.a.server.data.local.server.response

import kotlinx.serialization.Serializable

@Serializable
data class BasicResponse(
    val success: Boolean,
    val message: String
)
