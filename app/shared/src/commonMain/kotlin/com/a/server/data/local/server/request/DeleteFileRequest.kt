package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class DeleteFileRequest(
    val folderName: String,
    val files: List<String>
)
