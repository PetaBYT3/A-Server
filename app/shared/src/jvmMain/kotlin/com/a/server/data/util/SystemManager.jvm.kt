@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.util

actual class SystemManager actual constructor() {

    actual fun getSystemInfo(): String {
        val osName = System.getProperty("os.name").orEmpty().trim()
        val osVersion = System.getProperty("os.version").orEmpty().trim()
        val osArch = System.getProperty("os.arch").orEmpty().trim()

        val friendlyName = when {
            osName.startsWith("Linux", ignoreCase = true) -> readLinuxPrettyName() ?: osName
            osName.startsWith("Windows", ignoreCase = true) -> osName
            osName.startsWith("Mac", ignoreCase = true) -> "macOS"
            else -> osName
        }

        return buildString {
            append(friendlyName)
            if (osVersion.isNotEmpty()) append(" ($osVersion)")
            if (osArch.isNotEmpty()) append(" [$osArch]")
        }
    }

    private fun readLinuxPrettyName(): String? {
        val osRelease = java.io.File("/etc/os-release")
        if (!osRelease.exists()) return null

        return runCatching {
            osRelease.useLines { lines ->
                lines.firstOrNull { it.startsWith("PRETTY_NAME=") }
                    ?.substringAfter("=")
                    ?.trim()
                    ?.removeSurrounding("\"")
            }
        }.getOrNull()
    }

}