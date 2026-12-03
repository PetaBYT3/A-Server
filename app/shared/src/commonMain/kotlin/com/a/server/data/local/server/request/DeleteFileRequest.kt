package com.a.server.data.local.server.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeleteFileRequest(
    @SerialName("folderName")
    val folderName: String,
    val files: List<String>
)
