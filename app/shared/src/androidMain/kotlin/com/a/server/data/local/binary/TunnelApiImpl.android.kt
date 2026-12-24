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
        val registration = registerQuickTunnel() ?: return null

        val cacheDir = context.cacheDir
        val credentialFile = File(cacheDir, "tunnel_credential.json").apply {
            writeText(
                buildJsonObject {
                    put("AccountTag", registration.accountTag)
                    put("TunnelID", registration.tunnelId)
                    put("TunnelSecret", registration.secret)
                }.toString()
            )
        }

        val configurationFile = File(cacheDir, "tunnel_configuration.yml").apply {
            writeText(
                """
                    tunnel: ${registration.tunnelId}
                    credentials-file: ${credentialFile.absolutePath}
                    protocol: http2
                    ingress:
                        - hostname: ${registration.hostName}
                          service: http://$host:$port
                        - service: http_status:404
                """.trimIndent()
            )
        }

        val edgeIps = resolveEdgeIpV4(listOf("region1.v2.argotunnel.com", "region2.v2.argotunnel.com"))
        if (edgeIps.isEmpty()) {
            return null
        }

        val command = buildList {
            add(binaryFile.absolutePath)
            add("tunnel")
            add("--config")
            add(configurationFile.absolutePath)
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
    }

    private suspend fun registerQuickTunnel(): TunnelRegistration? {
        val response = httpClient.post("https://api.trycloudflare.com/tunnel") {
            contentType(ContentType.Application.Json)
            setBody("{}")
        }

        if (!response.status.isSuccess()) {
            return null
        }

        val body = response.bodyAsText()
        val result = JSONObject(body).getJSONObject("result")

        return TunnelRegistration(
            tunnelId = result.getString("id"),
            hostName = result.getString("hostname"),
            accountTag = result.getString("account_tag"),
            secret = result.getString("secret")
        )
    }

    private fun resolveEdgeIpV4(hosts: List<String>): List<String> {
        return buildList {
            hosts.forEach { host ->
                InetAddress.getAllByName(host).filterIsInstance<Inet4Address>().forEach {
                    add("${it.hostAddress}:7844")
                }
            }
        }
    }

    private data class TunnelRegistration(
        val tunnelId: String,
        val hostName: String,
        val accountTag: String,
        val secret: String
    )
    
}