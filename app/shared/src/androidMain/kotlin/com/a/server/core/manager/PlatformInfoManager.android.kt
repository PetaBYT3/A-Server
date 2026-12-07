@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
@file:SuppressLint("UsableSpace")

package com.a.server.core.manager

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File
import java.security.SecureRandom

actual class SystemManager actual constructor(): KoinComponent {

    private val context by inject<Context>()

    actual fun getInfo(): String {
        return "Android (${Build.VERSION.SDK_INT})"
    }

    actual fun copyText(text: String) {
        val clip = ClipData.newPlainText("Copied Text", text)

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(clip)
    }

    actual fun getPathSize(path: String): Long {
        val targetDir = File(path).takeIf { it.exists() } ?: context.filesDir
        val dirToMeasure = if (targetDir.isDirectory) targetDir else targetDir.parentFile ?: context.filesDir
        return StatFs(dirToMeasure.absolutePath).totalBytes
    }

    actual fun getFreeSize(): Long {
        return StatFs(context.filesDir.absolutePath).availableBytes
    }

    actual fun getTotalSize(): Long {
        return StatFs(context.filesDir.absolutePath).totalBytes
    }

    actual fun generateSecureRandomBytes(count: Int): ByteArray {
        val androidSecureRandom = SecureRandom()

        require(count >= 0) { "Byte count must not be negative: $count" }
        val bytes = ByteArray(count)
        if (count > 0) {
            androidSecureRandom.nextBytes(bytes)
        }
        return bytes
    }

}