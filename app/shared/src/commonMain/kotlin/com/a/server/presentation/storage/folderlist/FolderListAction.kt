package com.a.server.presentation.storage.folderlist

import com.a.server.domain.model.storage.FolderModel

sealed interface FolderListAction {

    data object ToggleSearchTextField: FolderListAction
    data class SearchTextField(val newQuery: String): FolderListAction

    data object ToggleUpsertFolderDialog: FolderListAction
    data class FolderNameToUpsertTextField(val newName: String): FolderListAction
    data class FolderMaxSizeToUpsertTextField(val newSize: Int): FolderListAction
    data object UpsertFolder: FolderListAction

    data class ToggleDeleteFolderDialog(val folder: FolderModel? = null): FolderListAction
    data object DeleteFolder: FolderListAction

}