package com.a.server.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Single

@Single
class NavigationState {
    private val _topLevel = MutableStateFlow(TopLevelDestinations.DASHBOARD)
    val topLevel = _topLevel.asStateFlow()

    val backStack: SnapshotStateList<NavigationKey> = mutableStateListOf(
        NavigationKey.DashboardMain
    )

    fun navigateTo(navigationKey: NavigationKey) {
        when (navigationKey) {
            NavigationKey.DashboardMain -> {
                backStack.clear()
                backStack.add(navigationKey)
                updateTopLevel(navigationKey)
            }
            NavigationKey.ApiListScreen,
            NavigationKey.AuthenticationList,
            NavigationKey.TableListScreen,
            NavigationKey.FolderListScreen -> {
                backStack.clear()
                backStack.addAll(listOf(NavigationKey.DashboardMain, navigationKey))
                updateTopLevel(navigationKey)
            }
            else -> {
                backStack.add(navigationKey)
            }
        }
    }

    fun navigateToDetail(navigationKey: NavigationKey) {
        val detailCategory = listOf(
            NavigationKey.AuthenticationDetail::class,
            NavigationKey.AuthenticationDocs::class,
            NavigationKey.TableDetailScreen::class,
            NavigationKey.SchemaScreen::class,
            NavigationKey.ExecuteSqlScreen::class,
            NavigationKey.FileListScreen::class
        )

        if (backStack.last()::class in detailCategory) {
            backStack[backStack.lastIndex] = navigationKey
        } else {
            backStack.add(navigationKey)
        }
    }

    fun replaceCurrent(navigationKey: NavigationKey) {
        backStack[backStack.lastIndex] = navigationKey
    }

    fun replaceCurrentIfSame(navigationKey: NavigationKey) {
        if (backStack.last()::class == navigationKey::class) {
            backStack[backStack.lastIndex] = navigationKey
        } else {
            backStack.add(navigationKey)
        }
    }

    fun replaceCurrentIf(
        targetNavigation: NavigationKey,
        targetReplace: NavigationKey
    ) {
        if (backStack.last()::class == targetReplace::class) {
            backStack[backStack.lastIndex] = targetNavigation
        } else {
            backStack.add(targetNavigation)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }

        backStack.lastOrNull()?.let { lastItem ->
            updateTopLevel(lastItem)
        }
    }

    private fun updateTopLevel(navigationKey: NavigationKey) {
        TopLevelDestinations.entries.find { it.key == navigationKey }?.let { topLevelDestinations ->
            _topLevel.update { topLevelDestinations }
        }
    }
}