package com.a.server.data.local.server.request

import kotlinx.serialization.Serializable

@Serializable
data class UploadFileRequest(
    val folderName: String,
    val fileName: String
)
