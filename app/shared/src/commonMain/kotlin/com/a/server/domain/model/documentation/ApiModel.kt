package com.a.server.domain.model.documentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionMark
import com.a.server.presentation.util.UiIcon

data class ApiModel(
    val category: ApiCategory,
    val api: Api,
    val title: String,
    val icon: UiIcon,
    val route: String,
    val method: String,
    val requests: List<RequestResponseModel> = emptyList(),
    val responses: List<RequestResponseModel> = emptyList(),
) {
    companion object {
        fun createInitialState(): ApiModel {
            return ApiModel(
                category = ApiCategory.AUTHENTICATION,
                api = Api.CURRENT,
                title = "",
                icon = UiIcon.Vector(Icons.Rounded.QuestionMark),
                route = "",
                method = "GET"
            )
        }
    }
}
