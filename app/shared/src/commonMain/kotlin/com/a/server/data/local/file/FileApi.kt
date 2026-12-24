package com.a.server.data.local.file

interface FileApi {

    fun getStorageFullSize(): Long
    fun getStorageFreeSize(): Long

    fun getAppDatabaseFilePath(): String
    fun getServerDatabaseFilePath(): String
    fun getStoragePath(): String

}