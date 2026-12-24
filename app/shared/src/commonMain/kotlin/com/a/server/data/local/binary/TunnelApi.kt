package com.a.server.data.local.binary

interface TunnelApi {

    suspend fun generateProcessBuilder(host: String, port: String): ProcessBuilder?

}