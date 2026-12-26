@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.presentation.util

import org.koin.core.annotation.Single

@Single
expect class SystemAction {

    fun copyText(text: String)

}