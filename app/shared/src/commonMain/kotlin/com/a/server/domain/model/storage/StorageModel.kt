package com.a.server.domain.model.storage

data class StorageModel(
    val storagePath: String = "",
    val totalSpace: Long = 0,
    val usedSpace: Long = 0,
    val freeSpace: Long = 0
)
