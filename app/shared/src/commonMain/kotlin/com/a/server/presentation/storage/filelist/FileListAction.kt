package com.a.server.presentation.storage.filelist

import com.a.server.domain.model.storage.FileModel

sealed interface FileListAction {
    data object SelectAllFiles: FileListAction
    data object UnselectAllFiles: FileListAction
    data class SelectFile(val file: FileModel): FileListAction
    data class UnselectFile(val file: FileModel): FileListAction
}