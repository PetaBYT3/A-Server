@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.local.file

import android.content.Context
import android.os.StatFs
import org.koin.core.annotation.Single
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@Single
actual class FileApiImpl: FileApi, KoinComponent {

    private val context by inject<Context>()

    override fun getStorageFullSize(): Long {
        return StatFs(context.filesDir.absolutePath).totalBytes
    }

    override fun getStorageFreeSize(): Long {
        return StatFs(context.filesDir.absolutePath).availableBytes
    }

    override fun getAppDatabaseFilePath(): String {
        return context.getDatabasePath("application_database.db").absolutePath
    }

    override fun getServerDatabaseFilePath(): String {
        return context.getDatabasePath("server_database.db").absolutePath
    }

    override fun getStoragePath(): String {
        return context.getExternalFilesDir(null)!!.absolutePath
    }

}