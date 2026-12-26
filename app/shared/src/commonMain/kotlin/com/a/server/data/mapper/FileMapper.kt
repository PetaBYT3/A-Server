package com.a.server.data.mapper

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

fun File.calculateSize(): Long {
    if (!this.exists()) return 0L

    if (this.isFile) return this.length()

    var totalSize = 0L
    val children = this.listFiles()

    if (children != null) {
        children.forEach { file ->
            totalSize += if (file.isDirectory) {
                file.calculateSize()
            } else {
                file.length()
            }
        }
    }

    return totalSize
}