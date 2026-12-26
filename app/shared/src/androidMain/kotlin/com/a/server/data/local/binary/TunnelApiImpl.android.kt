@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.local.binary

import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import org.json.JSONObject
import org.koin.core.annotation.Single
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.slf4j.MDC.put
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress

@Single
actual class TunnelApiImpl(
    private val httpClient: HttpClient
): TunnelApi, KoinComponent {

    private val context by inject<Context>()

    override suspend fun generateProcessBuilder(host: String, port: String): ProcessBuilder? {
        val binaryFile = File(context.applicationInfo.nativeLibraryDir, "libcloudflared.so")
        if (!binaryFile.exists()) return null

        val registration = registerQuickTunnel() ?: return null
        val cacheDir = context.cacheDir

        val credentialFile = File(cacheDir, "tunnel_creds.json").apply {
            writeText(
                buildJsonObject {
                    put("AccountTag", registration.accountTag)
                    put("TunnelID", registration.tunnelId)
                    put("TunnelSecret", registration.secret)
                }.toString()
            )
        }

        val configFile = File(cacheDir, "tunnel_config.yml").apply {
            writeText(
                """
                tunnel: ${registration.tunnelId}
                credentials-file: ${credentialFile.absolutePath}
                protocol: http2
                ingress:
                  - hostname: ${registration.hostname}
                    service: http://$host:$port
                  - service: http_status:404
                """.trimIndent()
            )
        }

        val edgeIps = resolveEdgeIpV4(
            listOf("region1.v2.argotunnel.com", "region2.v2.argotunnel.com")
        )
        if (edgeIps.isEmpty()) return null

        val command = buildList {
            add(binaryFile.absolutePath)
            add("tunnel")
            add("--config")
            add(configFile.absolutePath)
            add("--edge-ip-version")
            add("4")
            add("--no-autoupdate")
            edgeIps.take(4).forEach { ip ->
                add("--edge")
                add(ip)
            }
            add("run")
            add(registration.tunnelId)
        }

        return ProcessBuilder(command)
            .directory(cacheDir)
            .redirectErrorStream(true)
            .apply {
                environment()["HOME"] = cacheDir.absolutePath
                environment()["TMPDIR"] = cacheDir.absolutePath
            }
    }

    private suspend fun registerQuickTunnel(): TunnelRegistration? = withContext(Dispatchers.IO) {
        runCatching {
            val response = httpClient.post("https://api.trycloudflare.com/tunnel") {
                contentType(ContentType.Application.Json)
                setBody("{}")
            }
            if (!response.status.isSuccess()) return@runCatching null

            val result = JSONObject(response.bodyAsText()).getJSONObject("result")
            TunnelRegistration(
                tunnelId = result.getString("id"),
                hostname = result.getString("hostname"),
                accountTag = result.getString("account_tag"),
                secret = result.getString("secret")
            )
        }.getOrNull()
    }

    private suspend fun resolveEdgeIpV4(hosts: List<String>): List<String> = withContext(Dispatchers.IO) {
        buildList {
            hosts.forEach { host ->
                runCatching {
                    InetAddress.getAllByName(host)
                        .filterIsInstance<Inet4Address>()
                        .mapNotNull { it.hostAddress }
                        .forEach { add("$it:7844") }
                }
            }
        }.distinct()
    }

    private data class TunnelRegistration(
        val tunnelId: String,
        val hostname: String,
        val accountTag: String,
        val secret: String
    )
    
}