@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING", "UsableSpace")


package com.a.server.core.manager

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.security.SecureRandom

actual class SystemManager actual constructor() {

    actual fun getInfo(): String {
        val osName = System.getProperty("os.name") ?: "Unknown OS"
        val osVersion = System.getProperty("os.version") ?: "Unknown Version"

        return buildString {
            append(osName)
            append("($osVersion)")
        }
    }

    actual fun copyText(text: String) {
        val selection = StringSelection(text)
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard
        clipboard.setContents(selection, selection)
    }

    actual fun getPathSize(path: String): Long {
        val target = File(path).takeIf { it.exists() } ?: File(System.getProperty("user.home"))
        val dir = if (target.isDirectory) target else target.parentFile ?: File(System.getProperty("user.home"))
        return dir.totalSpace
    }

    actual fun getFreeSize(): Long {
        return File(System.getProperty("user.home")).usableSpace
    }

    actual fun getTotalSize(): Long {
        return File(System.getProperty("user.home")).totalSpace
    }

    actual fun generateSecureRandomBytes(count: Int): ByteArray {
        val jvmSecureRandom = SecureRandom()

        require(count >= 0) { "Byte count must not be negative: $count" }
        val bytes = ByteArray(count)
        if (count > 0) {
            jvmSecureRandom.nextBytes(bytes)
        }
        return bytes
    }

}