package com.a.server.domain.model.documentation

import kotlinx.serialization.Serializable

@Serializable
enum class Api {
    CURRENT,
    SIGN_UP,
    SIGN_IN,
    CHANGE_PASSWORD,
    GET_DATA,
    UPSERT_DATA,
    DELETE_DATA,
    EXECUTE_SQL,
    DOWNLOAD_FILE,
    UPLOAD_FILE,
    DELETE_FILE
}