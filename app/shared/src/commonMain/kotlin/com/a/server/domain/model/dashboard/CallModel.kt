package com.a.server.domain.model.dashboard

data class CallModel(
    val id: String,
    val route: String,
    val method: String,
    val statusCode: String,
    val statusValue: String,
    val timeStamp: String = "",
)
