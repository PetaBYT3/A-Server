package com.a.server.presentation.documentation.apidetail

import androidx.lifecycle.ViewModel
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.repository.DocumentationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
        _state.update { currentState ->
            currentState.copy(
                api = documentationRepository.getApi(api = api)
            )
        }
    }

}