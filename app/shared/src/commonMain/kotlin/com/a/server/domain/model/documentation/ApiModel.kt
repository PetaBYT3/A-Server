package com.a.server.domain.model.documentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionMark
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.not_available
import com.a.server.presentation.util.UiIcon
import org.jetbrains.compose.resources.StringResource

data class ApiModel(
    val category: ApiCategory,
    val api: Api,
    val title: StringResource,
    val icon: UiIcon,
    val route: String,
    val method: StringResource,
    val requestHeader: List<StringResource> = emptyList(),
    val requestBody: String? = null,
    val responseBody: List<ResponseBodyModel> = emptyList(),
) {
    companion object {
        fun createInitialState(): ApiModel {
            return ApiModel(
                category = ApiCategory.AUTHENTICATION,
                api = Api.CURRENT,
                title = Res.string.not_available,
                icon = UiIcon.Vector(Icons.Rounded.QuestionMark),
                route = "",
                method = Res.string.method_get
            )
        }
    }
}
