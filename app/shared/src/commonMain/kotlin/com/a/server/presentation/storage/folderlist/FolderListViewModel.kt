package com.a.server.presentation.storage.folderlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.storage.FolderModel
import com.a.server.domain.repository.StorageRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class FolderListViewModel(
    private val storageRepository: StorageRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {

    private val _state = MutableStateFlow(FolderListState())
    val state = _state.asStateFlow()

    init {
        getFolderList()
    }

    private fun getFolderList() {
        viewModelScope.launch {
            storageRepository.getFolders().collect { either ->
                either.onRight { folderModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            folders = folderModels,
                            isFoldersLoading = false
                        )
                    }
                    searchTextField("")
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isFoldersError = message,
                            isFoldersLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: FolderListAction) {
        when (action) {
            is FolderListAction.ToggleSearchTextField -> {
                toggleSearchTextField()
            }
            is FolderListAction.SearchTextField -> {
                searchTextField(action.newQuery)
            }
            is FolderListAction.ToggleUpsertFolderDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isUpsertFolderDialogVisible = !currentState.isUpsertFolderDialogVisible
                    )
                }
            }
            is FolderListAction.FolderNameToUpsertTextField -> {
                folderNameToUpsertTextField(action.newName)
            }
            is FolderListAction.FolderMaxSizeToUpsertTextField -> {
                folderMaxSizeToUpsertTextField(action.newSize)
            }
            FolderListAction.UpsertFolder -> {
                upsertFolder()
            }
            is FolderListAction.ToggleDeleteFolderDialog -> {
                toggleDeleteFolderDialog(action.folder)
            }
            FolderListAction.DeleteFolder -> {
                deleteFolder()
            }
        }
    }

    private fun toggleSearchTextField() {
        _state.update { currentState ->
            searchTextField("")
            currentState.copy(
                isSearchTextFieldVisible = !currentState.isSearchTextFieldVisible
            )
        }
    }

    private fun searchTextField(query: String) {
        _state.update { currentState ->
            currentState.copy(
                searchQuery = query,
                filteredFolders = if (query.isBlank()) {
                    currentState.folders
                } else {
                    currentState.folders.filter { folderModel ->
                        folderModel.name.contains(query, true)
                    }
                }
            )
        }
    }

    private fun folderNameToUpsertTextField(name: String) {
        _state.update { currentState ->
            currentState.copy(
                folderToUpsert = currentState.folderToUpsert.copy(
                    name = name
                )
            )
        }
    }

    private fun folderMaxSizeToUpsertTextField(size: Int) {
        _state.update { currentState ->
            currentState.copy(
                folderToUpsert = currentState.folderToUpsert.copy(
                    maxFileSizeMegabyte = size
                )
            )
        }
    }

    private fun upsertFolder() {
        viewModelScope.launch {
            storageRepository.upsertFolders(
                folderModels = listOf(_state.value.folderToUpsert)
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                    _state.update { currentState ->
                        currentState.copy(
                            folderToUpsert = FolderModel.createInitial()
                        )
                    }
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun toggleDeleteFolderDialog(folder: FolderModel?) {
        _state.update { currentState ->
            currentState.copy(
                folderToDelete = folder ?: currentState.folderToDelete,
                isDeleteFolderDialogVisible = !currentState.isDeleteFolderDialogVisible
            )
        }
    }

    private fun deleteFolder() {
        viewModelScope.launch {
            storageRepository.deleteFolders(
                folderNames = listOf(_state.value.folderToDelete.name)
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

}