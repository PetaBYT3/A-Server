@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.presentation.util

import org.koin.core.annotation.Single
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

@Single
actual class SystemAction {

    actual fun copyText(text: String) {
        val selection = StringSelection(text)
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard

        clipboard.setContents(selection, selection)
    }

}