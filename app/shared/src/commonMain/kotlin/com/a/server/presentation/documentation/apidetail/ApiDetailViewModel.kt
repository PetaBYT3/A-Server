package com.a.server.presentation.documentation.apidetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.repository.DocumentationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class ApiDetailViewModel(
    @InjectedParam
    private val api: Api,
    private val documentationRepository: DocumentationRepository
): ViewModel() {

    private val _state = MutableStateFlow(ApiDetailState())
    val state = _state.asStateFlow()

    init {
        getApi()
    }

    private fun getApi() {
        viewModelScope.launch {
            documentationRepository.getApi(
                api = api
            ).collect { either ->
                either.onRight { apiModel ->
                    _state.update { currentState ->
                        currentState.copy(
                            api = apiModel,
                            isApiLoading = false
                        )
                    }
                }.onLeft { message ->
                    _state.update { currentState ->
                        currentState.copy(
                            isApiError = message,
                            isApiLoading = false
                        )
                    }
                }
            }
        }
    }

}