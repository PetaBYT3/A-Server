package com.a.server.domain.model.storage

data class FolderModel(
    val name: String,
    val maxFileSizeMegabyte: Int
) {
    companion object {
        fun createInitial(): FolderModel {
            return FolderModel(
                name = "",
                maxFileSizeMegabyte = 50,
            )
        }
    }
}
