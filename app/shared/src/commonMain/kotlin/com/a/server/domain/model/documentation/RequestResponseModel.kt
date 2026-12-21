package com.a.server.domain.model.documentation

data class RequestResponseModel(
    val note: String? = null,
    val header: List<String> = emptyList(),
    val body: String? = null,
)
