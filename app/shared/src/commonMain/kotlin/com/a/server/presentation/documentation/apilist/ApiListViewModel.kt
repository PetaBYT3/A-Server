package com.a.server.presentation.documentation.apilist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.repository.DocumentationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class ApiListViewModel(
    private val documentationRepository: DocumentationRepository
): ViewModel() {

    private val _state = MutableStateFlow(ApiListState())
    val state = _state.asStateFlow()

    init {
        getApis()
    }

    private fun getApis() {
        viewModelScope.launch {
            documentationRepository.getApis().collect { either ->
                either.onRight { apiModels ->
                    _state.update { currentState ->
                        currentState.copy(
                            apis = apiModels,
                            isApisLoading = false
                        )
                    }
                    searchTextField("")
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isApisError = message,
                            isApisLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: ApiListAction) {
        when (action) {
            ApiListAction.ToggleSearchTextField -> {
                toggleSearchTextField()
            }
            is ApiListAction.SearchTextField -> {
                searchTextField(action.newQuery)
            }
        }
    }

    private fun toggleSearchTextField() {
        _state.update { currentState ->
            searchTextField("")
            currentState.copy(
                isSearchTextFieldVisible = !currentState.isSearchTextFieldVisible,
            )
        }
    }

    private fun searchTextField(query: String) {
        _state.update { currentState ->
            currentState.copy(
                searchQuery = query,
                filteredApis = if (query.isBlank()) {
                    currentState.apis
                } else {
                    currentState.apis.filter { apiModel ->
                        apiModel.title.contains(query, true)
                    }
                }
            )
        }
    }

}