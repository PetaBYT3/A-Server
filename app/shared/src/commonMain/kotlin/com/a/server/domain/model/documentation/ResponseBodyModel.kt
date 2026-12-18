package com.a.server.domain.model.documentation

import org.jetbrains.compose.resources.StringResource

data class ResponseBodyModel(
    val responseBody: String,
    val note: StringResource? = null
)
