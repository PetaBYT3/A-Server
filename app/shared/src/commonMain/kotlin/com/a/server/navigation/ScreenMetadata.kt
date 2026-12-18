package com.a.server.navigation

import androidx.annotation.StringRes
import org.jetbrains.compose.resources.StringResource

data class ScreenMetadata(
    val screenKey: NavigationKey,
    @StringRes
    val title: StringResource
)
