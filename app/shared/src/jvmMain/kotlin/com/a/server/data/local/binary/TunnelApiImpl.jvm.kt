@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.local.binary

import org.koin.core.annotation.Single
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Single
actual class TunnelApiImpl : TunnelApi {

    override suspend fun generateProcessBuilder(host: String, port: String): ProcessBuilder? {
        val osName = System.getProperty("os.name").lowercase()
        val binaryFileName = when {
            osName.contains("win") -> "cloudflared_windows_amd64.exe"
            else -> "cloudflared_linux_amd64"
        }

        val binaryFile = extractBinaryFromResources(binaryFileName) ?: return null

        val command =  buildList {
            add(binaryFile.absolutePath)
            add("tunnel")
            add("--url")
            add("http://$host:$port")
        }

        binaryFile.setExecutable(true)

        return ProcessBuilder(command)
    }

    private fun extractBinaryFromResources(resourceName: String): File? {
        val inputStream = javaClass.classLoader.getResourceAsStream(resourceName)
            ?: javaClass.getResourceAsStream("/$resourceName")
            ?: return null

        val baseDir = File(System.getProperty("user.home"), ".cache/a-server/bin").apply {
            mkdirs()
        }
        val targetFile = File(baseDir, resourceName)
        val tempFile = File(baseDir, "$resourceName.tmp")

        inputStream.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        if (!System.getProperty("os.name").lowercase().contains("win")) {
            val ok = tempFile.setExecutable(true, true)
            if (!ok) {
                ProcessBuilder("chmod", "755", tempFile.absolutePath).start().waitFor()
            }
        }

        Files.move(
            tempFile.toPath(),
            targetFile.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        )

        return targetFile
    }

}