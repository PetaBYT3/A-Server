package com.a.server.presentation.storage.filelist

import com.a.server.domain.model.storage.FileModel

sealed interface FileListAction {

    data object ToggleDeleteAllFileDialog: FileListAction
    data object DeleteAllFile: FileListAction

    data class ToggleDeleteFileDialog(val fileModel: FileModel? = null): FileListAction
    data object DeleteFile: FileListAction

}