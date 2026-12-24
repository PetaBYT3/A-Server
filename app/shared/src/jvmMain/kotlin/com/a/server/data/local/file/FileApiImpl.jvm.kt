@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.local.file

import org.koin.core.annotation.Single
import java.io.File

@Single
actual class FileApiImpl: FileApi {

    private val appDirectory = File(System.getProperty("user.home"), ".A Server").apply {
        if (!exists()) mkdirs()
    }
    private val databaseDirectory = File(appDirectory, "Database").apply {
        if (!exists()) mkdirs()
    }

    override fun getStorageFullSize(): Long {
        return File(System.getProperty("user.home")).totalSpace
    }

    override fun getStorageFreeSize(): Long {
        return File(System.getProperty("user.home")).usableSpace
    }

    override fun getAppDatabaseFilePath(): String {
        return File(databaseDirectory, "application_database.db").absolutePath
    }

    override fun getServerDatabaseFilePath(): String {
        return File(databaseDirectory, "server_database.db").absolutePath
    }

    override fun getStoragePath(): String {
        return File(appDirectory, "Storage").apply { mkdirs() }.absolutePath
    }

}