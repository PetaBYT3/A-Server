package com.a.server.domain.model.storage

data class FileModel(
    val name: String,
    val size: String,
    val absolutePath: String
) {
    companion object {
        fun createInitial(): FileModel {
            return FileModel(
                name = "",
                size = "",
                absolutePath = ""
            )
        }
    }
}
