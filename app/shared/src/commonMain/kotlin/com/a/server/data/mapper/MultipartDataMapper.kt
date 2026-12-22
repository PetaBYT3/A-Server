package com.a.server.data.mapper

import io.ktor.http.content.MultiPartData
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.utils.io.ByteReadChannel
import kotlinx.serialization.json.Json

suspend inline fun <reified T> MultiPartData.toJson(
    partName: String = "meta",
    json: Json = Json { ignoreUnknownKeys = true }
): T? {
    var result: T? = null

    forEachPart { partData ->
        try {
            if (partData is PartData.FormItem && partData.name == partName && result == null) {
                result = json.decodeFromString<T>(partData.value)
            }
        } finally {
            partData.dispose()
        }
    }
    return result
}

suspend fun MultiPartData.toByteReadChannel(
    partName: String = "meta"
): ByteReadChannel? {
    var result: ByteReadChannel? = null

    forEachPart { partData ->
        try {
            if (partData is PartData.FileItem && partData.name == partName && result == null) {
                result = partData.provider()
            }
        } finally {
            partData.dispose()
        }
    }
    return result
}