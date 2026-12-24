package com.a.server.domain.model.dashboard

import com.a.server.core.util.toReadableSize

data class DatabaseInfo(
    val tables: Int,
    val operations: Int,
    val size: String
) {
    companion object {
        fun createInitial(): DatabaseInfo {
            return DatabaseInfo(
                tables = 0,
                operations = 0,
                size = 0L.toReadableSize()
            )
        }
    }
}
