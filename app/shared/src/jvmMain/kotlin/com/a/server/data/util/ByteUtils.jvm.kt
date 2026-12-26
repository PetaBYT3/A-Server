package com.a.server.data.util

import java.security.SecureRandom

actual fun generateRandomSecureBytes(count: Int): ByteArray {
    val jvmSecureRandom = SecureRandom()
    val bytes = ByteArray(count)
    if (count > 0) {
        jvmSecureRandom.nextBytes(bytes)
    }

    return bytes
}