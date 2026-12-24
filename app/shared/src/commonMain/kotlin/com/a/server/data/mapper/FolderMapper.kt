package com.a.server.data.mapper

import com.a.server.domain.model.storage.FolderModel
import java.io.File

fun File.toFolderModel(): FolderModel {
    return FolderModel(
        name = this.name
    )
}

fun Array<out File>?.toSortedFolderModel(): List<FolderModel> {
    if (this == null) {
        return emptyList()
    }

    val folderModels = this.filter { file ->
        file.isDirectory
    }.map { file ->
        FolderModel(
            name = file.name
        )
    }

    return folderModels
}