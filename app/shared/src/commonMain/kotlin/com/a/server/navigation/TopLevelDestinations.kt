package com.a.server.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Lock
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.authentication
import aserver.app.shared.generated.resources.dashboard
import aserver.app.shared.generated.resources.database
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.documentation
import aserver.app.shared.generated.resources.storage
import aserver.app.shared.generated.resources.storage_24px
import com.a.server.presentation.util.UiIcon
import com.a.server.presentation.util.UiText

enum class TopLevelDestinations(
    val key: NavigationKey,
    val icon: UiIcon,
    val label: UiText
) {
    DASHBOARD(
        key = NavigationKey.DashboardMain,
        icon = UiIcon.Vector(Icons.Rounded.Dashboard),
        label = UiText.Resource(Res.string.dashboard)
    ),
    DOCUMENTATION(
        key = NavigationKey.ApiListScreen,
        icon = UiIcon.Vector(Icons.Rounded.DocumentScanner),
        label = UiText.Resource(Res.string.documentation)
    ),
    AUTHENTICATION(
        key = NavigationKey.AuthenticationList,
        icon = UiIcon.Vector(Icons.Rounded.Lock),
        label = UiText.Resource(Res.string.authentication)
    ),
    DATABASE(
        key = NavigationKey.TableListScreen,
        icon = UiIcon.Resource(Res.drawable.database_24px),
        label = UiText.Resource(Res.string.database)
    ),
    STORAGE(
        key = NavigationKey.FolderListScreen,
        icon = UiIcon.Resource(Res.drawable.storage_24px),
        label = UiText.Resource(Res.string.storage)
    )
}