@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.local.binary

import org.koin.core.annotation.Single
import java.io.File

@Single
actual class TunnelApiImpl : TunnelApi {

    override suspend fun generateProcessBuilder(host: String, port: String): ProcessBuilder? {
        val osName = System.getProperty("os.name").lowercase()
        val binaryFileName = when {
            osName.contains("win") -> "cloudflared_windows_amd64.exe"
            else -> "cloudflared_linux_amd64"
        }

        val tempDir = System.getProperty("java.io.tmpdir")
        val binaryFile = File(tempDir, binaryFileName)

        val command =  buildList {
            add(binaryFile.absolutePath)
            add("tunnel")
            add("--url")
            add("http://$host:$port")
        }



        return ProcessBuilder(command)
    }

}