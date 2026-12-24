package com.a.server.presentation.storage.filelist

import com.a.server.domain.model.storage.FileModel

data class FileListState(
    val isDeleteAllFileDialogVisible: Boolean = false,

    val isDeleteFileDialogVisible: Boolean = false,
    val fileToDelete: FileModel = FileModel.createInitial(),

    val isFilesLoading: Boolean = true,
    val isFilesError: String? = null,
    val files: List<FileModel> = emptyList()
)
