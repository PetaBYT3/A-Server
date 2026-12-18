package com.a.server.presentation.documentation.apilist

import androidx.lifecycle.ViewModel
import com.a.server.domain.repository.DocumentationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
        _state.update { currentState ->
            currentState.copy(
                apis = documentationRepository.getApis()
            )
        }
    }

}