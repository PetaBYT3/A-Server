package com.a.server.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

sealed interface UiIcon {
    data class Vector(val imageVector: ImageVector) : UiIcon
    data class Resource(val resId: DrawableResource) : UiIcon

    @Composable
    fun asIcon(): ImageVector {
        return when (this) {
            is Vector -> imageVector
            is Resource -> vectorResource(resId)
        }
    }
}