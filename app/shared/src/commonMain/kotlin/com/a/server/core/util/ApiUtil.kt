package com.a.server.core.util

import com.a.server.core.manager.SystemManager

private const val BASE64_URL_CHARS =
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

private fun ByteArray.toBase64UrlNoPadding(): String {
    val out = StringBuilder((size * 4 + 2) / 3)
    var i = 0
    while (i < size) {
        val b0 = this[i].toInt() and 0xFF
        val has1 = i + 1 < size
        val has2 = i + 2 < size
        val b1 = if (has1) this[i + 1].toInt() and 0xFF else 0
        val b2 = if (has2) this[i + 2].toInt() and 0xFF else 0

        val chunk = (b0 shl 16) or (b1 shl 8) or b2
        out.append(BASE64_URL_CHARS[(chunk ushr 18) and 0x3F])
        out.append(BASE64_URL_CHARS[(chunk ushr 12) and 0x3F])
        if (has1) out.append(BASE64_URL_CHARS[(chunk ushr 6) and 0x3F])
        if (has2) out.append(BASE64_URL_CHARS[chunk and 0x3F])
        i += 3
    }
    return out.toString()
}

fun buildApiKey(
    prefix: String = "a_server",
    secretBytes: Int = 32
): String {
    val systemManager = SystemManager()

    val keyId = systemManager.generateSecureRandomBytes(6)
        .joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }

    val secret = systemManager.generateSecureRandomBytes(secretBytes).toBase64UrlNoPadding()

    return "${prefix}_${keyId}_${secret}"
}