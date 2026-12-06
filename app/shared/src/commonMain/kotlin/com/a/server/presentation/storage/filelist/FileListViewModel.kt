package com.a.server.presentation.storage.filelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.StorageRepository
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
    private val storageRepository: StorageRepository
): ViewModel() {
    
    private val _state = MutableStateFlow(FileListState())
    val state = _state.asStateFlow()

    init {
        getFileList()
    }

    fun getFileList() {
        viewModelScope.launch { 
            storageRepository.getFiles(
                folderName = folderName
            ).collect { either ->
                either.onRight { fileModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            fileList = fileModels,
                            isFileListLoading = false
                        )
                    }
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isFileListError = message,
                            isFileListLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: FileListAction) {
        when (action) {
            FileListAction.SelectAllFiles -> {
                _state.update { currentState ->
                    currentState.copy(
                        selectedFile = currentState.fileList
                    )
                }
            }
            FileListAction.UnselectAllFiles -> {
                _state.update { currentState ->
                    currentState.copy(
                        selectedFile = emptyList()
                    )
                }
            }
            is FileListAction.SelectFile -> {
                _state.update { currentState ->
                    currentState.copy(
                        selectedFile = currentState.selectedFile + action.file
                    )
                }
            }
            is FileListAction.UnselectFile -> {
                _state.update { currentState ->
                    currentState.copy(
                        selectedFile = currentState.selectedFile.filterNot { it.name == action.file.name }
                    )
                }
            }
        }
    }
    
}