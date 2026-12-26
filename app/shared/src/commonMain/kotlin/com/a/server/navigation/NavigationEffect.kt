package com.a.server.navigation

sealed interface NavigationEffect {
    data class ShowSnackBar(val message: String): NavigationEffect
    data object NavigateBack: NavigationEffect
    data class CopyText(val message: String, val text: String): NavigationEffect
}