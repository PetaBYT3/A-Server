package com.a.server.presentation.storage.filelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.storage.FileModel
import com.a.server.domain.repository.StorageRepository
import com.a.server.navigation.NavigationEffect
import com.a.server.presentation.util.ScreenEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class FileListViewModel(
    @InjectedParam
    private val folderName: String,
    private val storageRepository: StorageRepository,
    private val screenEffect: ScreenEffect
): ViewModel() {
    
    private val _state = MutableStateFlow(FileListState())
    val state = _state.asStateFlow()

    init {
        getFiles()
    }

    fun getFiles() {
        viewModelScope.launch { 
            storageRepository.getFiles(
                folderName = folderName
            ).collect { either ->
                either.onRight { fileModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            files = fileModels,
                            isFilesLoading = false
                        )
                    }
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isFilesError = message,
                            isFilesLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: FileListAction) {
        when (action) {
            FileListAction.ToggleDeleteAllFileDialog -> {
                _state.update { currentState ->
                    currentState.copy(
                        isDeleteAllFileDialogVisible = !currentState.isDeleteAllFileDialogVisible
                    )
                }
            }
            FileListAction.DeleteAllFile -> {
                deleteAllFile()
            }
            is FileListAction.ToggleDeleteFileDialog -> {
                toggleDeleteFileDialog(action.fileModel)
            }
            FileListAction.DeleteFile -> {
                deleteFile()
            }
        }
    }

    private fun deleteAllFile() {
        viewModelScope.launch {
            storageRepository.deleteFiles(
                folderName = folderName,
                fileNames = _state.value.files.map { it.name }
            ).collect { either ->
                either.onRight { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }.onLeft { message ->
                    screenEffect.sendEffect(NavigationEffect.ShowSnackBar(message))
                }
            }
        }
    }

    private fun toggleDeleteFileDialog(file: FileModel?) {
        _state.update { currentState ->
            currentState.copy(
                fileToDelete = file ?: currentState.fileToDelete,
                isDeleteFileDialogVisible = !currentState.isDeleteFileDialogVisible
            )
        }
    }

    private fun deleteFile() {
        viewModelScope.launch {
            storageRepository.deleteFiles(
                folderName = folderName,
                fileNames = listOf(_state.value.fileToDelete.name)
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