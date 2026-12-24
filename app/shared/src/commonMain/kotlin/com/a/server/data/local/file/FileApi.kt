package com.a.server.data.local.file

interface FileApi {

    fun getAppDatabaseFilePath(): String
    fun getServerDatabaseFilePath(): String
    fun getStoragePath(): String

}