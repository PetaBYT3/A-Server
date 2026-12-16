package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class ChangePasswordRequest(
    val email: String,
    val oldPassword: String,
    val newPassword: String
)
