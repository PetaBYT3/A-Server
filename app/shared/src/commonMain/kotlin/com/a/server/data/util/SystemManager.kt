@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.a.server.data.util

expect class SystemManager() {

    fun getSystemInfo(): String

}