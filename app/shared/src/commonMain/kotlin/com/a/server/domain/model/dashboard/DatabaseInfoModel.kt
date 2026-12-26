package com.a.server.domain.model.dashboard

import com.a.server.data.mapper.toReadableSize


data class DatabaseInfoModel(
    val tables: Int,
    val operations: Int,
    val size: String
) {
    companion object {
        fun createInitial(): DatabaseInfoModel {
            return DatabaseInfoModel(
                tables = 0,
                operations = 0,
                size = 0L.toReadableSize()
            )
        }
    }
}
