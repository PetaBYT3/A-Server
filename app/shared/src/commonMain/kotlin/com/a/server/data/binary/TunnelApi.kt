package com.a.server.data.binary

interface TunnelApi {

    suspend fun generateProcessBuilder(host: String, port: String): ProcessBuilder?

}