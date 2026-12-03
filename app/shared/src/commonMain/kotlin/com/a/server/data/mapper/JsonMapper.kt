package com.a.server.data.mapper

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

inline fun <reified T> JsonObject.decode(
    json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
): T {
    return json.decodeFromJsonElement<T>(this)
}