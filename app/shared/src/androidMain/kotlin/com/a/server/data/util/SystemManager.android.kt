@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.util

import android.content.Context
import android.os.Build
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual class SystemManager actual constructor(): KoinComponent {

    private val context by inject<Context>()

    actual fun getSystemInfo(): String {
        return "Android ${Build.VERSION.SDK_INT}"
    }

}