package com.a.server.data.util

import java.security.SecureRandom

actual fun generateRandomSecureBytes(count: Int): ByteArray {
    val androidSecureRandom = SecureRandom()
    val bytes = ByteArray(count)
    if (count > 0) {
        androidSecureRandom.nextBytes(bytes)
    }

    return bytes
}