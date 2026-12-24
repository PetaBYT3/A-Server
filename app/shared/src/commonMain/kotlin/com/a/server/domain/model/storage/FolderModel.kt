package com.a.server.domain.model.storage

data class FolderModel(
    val name: String
) {
    companion object {
        fun createInitial(): FolderModel {
            return FolderModel(
                name = ""
            )
        }
    }
}
