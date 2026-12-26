@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.presentation.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import org.koin.core.annotation.Single
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@Single
actual class SystemAction: KoinComponent {

    private val context by inject<Context>()

    actual fun copyText(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText(null, text)
        clipboard.setPrimaryClip(clip)
    }

}