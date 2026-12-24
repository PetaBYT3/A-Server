package com.a.server.data.mapper

import com.a.server.core.util.toReadableSize
import com.a.server.domain.model.storage.FileModel
import java.io.File

fun File.toFileModel(): FileModel {
    return FileModel(
        name = this.name,
        size = this.length().toReadableSize(),
        absolutePath = this.absolutePath
    )
}

fun Array<out File>?.toSortedFileModel(): List<FileModel> {
    if (this == null) {
        return emptyList()
    }

    val fileModels = this.map { file ->
        FileModel(
            name = file.name,
            size = file.length().toReadableSize(),
            absolutePath = file.absolutePath
        )
    }

    return fileModels
}