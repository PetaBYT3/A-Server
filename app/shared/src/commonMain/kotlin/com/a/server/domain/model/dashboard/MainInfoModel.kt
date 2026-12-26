package com.a.server.domain.model.dashboard

import com.a.server.data.mapper.toFormattedDuration

data class MainInfoModel(
    val uptime: String,
    val isServerOnline: Boolean,
    val isTunnelOnline: Boolean,
    val localUrl: String?,
    val publicUrl: String?,
    val apiKey: String
) {
    companion object {
        fun createInitial(): MainInfoModel {
            return MainInfoModel(
                uptime = 0L.toFormattedDuration(),
                isServerOnline = false,
                isTunnelOnline = false,
                localUrl = null,
                publicUrl = null,
                apiKey = ""
            )
        }
    }
}
