package com.a.server.domain.model.dashboard

import com.a.server.data.mapper.toReadableSize


data class StorageInfoModel(
    val storagePath: String,
    val totalSize: String,
    val usedSize: String
) {
    companion object {
        fun createInitial(): StorageInfoModel {
            return StorageInfoModel(
                storagePath = "",
                totalSize = 0L.toReadableSize(),
                usedSize = 0L.toReadableSize()
            )
        }
    }
}
