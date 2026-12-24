package com.a.server.presentation.storage.folderlist

import com.a.server.domain.model.storage.FolderModel

data class FolderListState(
    val isSearchTextFieldVisible: Boolean = false,
    val searchQuery: String = "",

    val isUpsertFolderDialogVisible: Boolean = false,
    val folderToUpsert: FolderModel = FolderModel.createInitial(),

    val isDeleteFolderDialogVisible: Boolean = false,
    val folderToDelete: FolderModel = FolderModel.createInitial(),

    val isFoldersLoading: Boolean = true,
    val isFoldersError: String? = null,
    val folders: List<FolderModel> = emptyList(),
    val filteredFolders: List<FolderModel> = emptyList(),
)
