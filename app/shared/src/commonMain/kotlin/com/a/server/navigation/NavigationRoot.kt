package com.a.server.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowWidthSizeClass
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.auth_select
import aserver.app.shared.generated.resources.documentation_select
import aserver.app.shared.generated.resources.folder_select
import aserver.app.shared.generated.resources.table_select
import com.a.server.navigation.scene.ListDetailScene
import com.a.server.navigation.scene.rememberListDetailSceneStrategy
import com.a.server.presentation.ScreenEffect
import com.a.server.presentation.authentication.docs.AuthenticationDocsScreen
import com.a.server.presentation.authentication.userdetail.AuthenticationDetailScreen
import com.a.server.presentation.authentication.userlist.AuthenticationListScreen
import com.a.server.presentation.dashboard.main.DashboardMainScreen
import com.a.server.presentation.database.docs.DatabaseDocumentationScreen
import com.a.server.presentation.database.executesql.DatabaseExecuteSqlScreen
import com.a.server.presentation.database.scheme.DatabaseSchemeScreen
import com.a.server.presentation.database.tabledetail.TableDetailScreen
import com.a.server.presentation.database.tablelist.TableListScreen
import com.a.server.presentation.documentation.apidetail.ApiDetailScreen
import com.a.server.presentation.documentation.apilist.ApiListScreen
import com.a.server.presentation.storage.filedetail.FileDetailScreen
import com.a.server.presentation.storage.filelist.FileListScreen
import com.a.server.presentation.storage.folderlist.FolderListScreen
import com.a.server.presentation.ui.DetailPlaceholder
import com.a.server.presentation.ui.FadeAnimatedContent
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun NavigationRoot(
    navigationState: NavigationState = koinInject(),
    screenEffect: ScreenEffect = koinInject()
) {
    val adaptiveInfo = currentWindowAdaptiveInfoV2().windowSizeClass
    val windowSize = adaptiveInfo.windowWidthSizeClass
    val snackBarHostState = remember { SnackbarHostState() }
    val topLevel by navigationState.topLevel.collectAsStateWithLifecycle()

    EffectLauncher(
        snackBarHostState = snackBarHostState,
        screenNavigationEffect = screenEffect.effect
    )

    NavigationSuiteScaffold(
        layoutType = when (windowSize) {
            WindowWidthSizeClass.COMPACT -> NavigationSuiteType.NavigationBar
            WindowWidthSizeClass.MEDIUM -> NavigationSuiteType.WideNavigationRailCollapsed
            else -> NavigationSuiteType.WideNavigationRailExpanded
        },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            wideNavigationRailColors = WideNavigationRailDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ),
        navigationSuiteItems = {
            TopLevelDestinations.entries.fastForEach { topLevelDestinations ->
                item(
                    selected = topLevel == topLevelDestinations,
                    onClick = {
                        navigationState.navigateTo(topLevelDestinations.key)
                    },
                    icon = {
                        Icon(
                            imageVector = topLevelDestinations.icon.asIcon(),
                            contentDescription = topLevelDestinations.label.asString()
                        )
                    },
                    label = {
                        if (windowSize == WindowWidthSizeClass.EXPANDED) {
                            Text(
                                text = topLevelDestinations.label.asString()
                            )
                        }
                    }
                )
            }
        },
        content = {
            Scaffold(
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            val validStack = navigationState.backStack.filter { navigationKey ->
                                navigationKey != NavigationKey.DashboardMain
                            }
                            IconButton(
                                onClick = { navigationState.navigateBack() },
                                content = { Icon(Icons.Rounded.ArrowBack, null) },
                                enabled = validStack.size > 1
                            )
                        },
                        title = {
                            FadeAnimatedContent(topLevel) { targetState ->
                                Text(
                                    modifier = Modifier
                                        .width(300.dp),
                                    text = targetState.label.asString()
                                )
                            }
                        }
                    )
                },
                content = { innerPadding ->
                    NavDisplay(
                        modifier = Modifier
                            .padding(innerPadding),
                        backStack = navigationState.backStack,
                        onBack = { navigationState.navigateBack() },
                        sceneStrategies = listOf(
                            rememberListDetailSceneStrategy()
                        ),
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator()
                        ),
                        entryProvider = entryProvider {
                            //Dashboard
                            entry<NavigationKey.DashboardMain>(
                                content = { DashboardMainScreen() }
                            )

                            //Authentication
                            entry<NavigationKey.AuthenticationList>(
                                metadata = ListDetailScene.listPane(
                                    placeholder = {
                                        DetailPlaceholder(
                                            message = stringResource(Res.string.auth_select)
                                        )
                                    }
                                ),
                                content = { AuthenticationListScreen() }
                            )
                            entry<NavigationKey.AuthenticationDetail>(
                                metadata = ListDetailScene.detailPane(),
                                content = { AuthenticationDetailScreen(it.authId) }
                            )
                            entry<NavigationKey.AuthenticationDocs>(
                                content = { AuthenticationDocsScreen() }
                            )

                            //Database
                            entry<NavigationKey.TableListScreen>(
                                metadata = ListDetailScene.listPane(
                                    placeholder = {
                                        DetailPlaceholder(
                                            message = stringResource(Res.string.table_select)
                                        )
                                    }
                                ),
                                content = { TableListScreen() }
                            )
                            entry<NavigationKey.TableDetailScreen>(
                                metadata = ListDetailScene.detailPane(),
                                content = { TableDetailScreen(it.tableName) }
                            )
                            entry<NavigationKey.SchemaScreen>(
                                content = { DatabaseSchemeScreen() }
                            )
                            entry<NavigationKey.DatabaseDocumentationScreen>(
                                content = { DatabaseDocumentationScreen() }
                            )
                            entry<NavigationKey.ExecuteSqlScreen>(
                                metadata = ListDetailScene.detailPane(),
                                content = { DatabaseExecuteSqlScreen() }
                            )

                            //Storage
                            entry<NavigationKey.FolderListScreen>(
                                metadata = ListDetailScene.listPane(
                                    placeholder = {
                                        DetailPlaceholder(
                                            message = stringResource(Res.string.folder_select)
                                        )
                                    }
                                ),
                                content = { FolderListScreen() }
                            )
                            entry<NavigationKey.FileListScreen>(
                                metadata = ListDetailScene.detailPane(),
                                content = { FileListScreen(it.folderName) }
                            )
                            entry<NavigationKey.FileDetailScreen>(
                                metadata = ListDetailScene.detailPane(),
                                content = { FileDetailScreen(it.filePath) }
                            )

                            //Documentation
                            entry<NavigationKey.ApiListScreen>(
                                metadata = ListDetailScene.listPane {
                                    DetailPlaceholder(
                                        message = stringResource(Res.string.documentation_select)
                                    )
                                },
                                content = { ApiListScreen() }
                            )
                            entry<NavigationKey.ApiDetailScreen>(
                                metadata = ListDetailScene.detailPane(),
                                content = { ApiDetailScreen(it.api) }
                            )
                        },
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        popTransitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        predictivePopTransitionSpec = { progress ->
                            fadeIn() togetherWith fadeOut()
                        },
                    )
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackBarHostState)
                }
            )
        }
    )
}