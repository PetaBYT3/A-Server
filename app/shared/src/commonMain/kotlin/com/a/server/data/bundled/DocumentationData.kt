package com.a.server.data.bundled

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.authenticate
import aserver.app.shared.generated.resources.authorization
import aserver.app.shared.generated.resources.change_password
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.delete_data
import aserver.app.shared.generated.resources.delete_data_note
import aserver.app.shared.generated.resources.get_data
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.method_post
import aserver.app.shared.generated.resources.relation_false_note
import aserver.app.shared.generated.resources.relation_true_note
import aserver.app.shared.generated.resources.sign_in
import aserver.app.shared.generated.resources.sign_up
import aserver.app.shared.generated.resources.upsert_data
import aserver.app.shared.generated.resources.upsert_data_note
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.core.util.toPrettyJson
import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.request.ChangePasswordRequest
import com.a.server.data.local.server.request.DeleteDataRequest
import com.a.server.data.local.server.request.GetDataRequest
import com.a.server.data.local.server.request.UpsertDataRequest
import com.a.server.data.local.server.response.AuthenticationResponse
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.data.local.server.response.DataResponse
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiCategory
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.model.documentation.ResponseBodyModel
import com.a.server.presentation.util.UiIcon
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

val documentationData = listOf(
    ApiModel(
        category = ApiCategory.AUTHENTICATION,
        api = Api.CURRENT,
        title = Res.string.authenticate,
        icon = UiIcon.Vector(Icons.Rounded.Lock),
        route = "/authentication/current",
        method = Res.string.method_get,
        requestHeader = listOf(
            Res.string.x_api_key,
            Res.string.authorization
        ),
        responseBody = listOf(
            ResponseBodyModel(
                responseBody = CurrentResponse(
                    success = true,
                    message = "Authenticated",
                    id = "123",
                    email = "example@mail.com"
                ).toPrettyJson()
            )
        )
    ),
    ApiModel(
        category = ApiCategory.AUTHENTICATION,
        api = Api.SIGN_UP,
        title = Res.string.sign_up,
        icon = UiIcon.Vector(Icons.Rounded.Lock),
        route = "/authentication/sign-up",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = AuthenticationRequest(
            email = "example@mail.com",
            password = "secret123"
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                responseBody = AuthenticationResponse(
                    success = true,
                    message = "Authenticated",
                    token = "jI2Kms.sd2Kns5.9w0asM"
                ).toPrettyJson()
            )
        )
    ),
    ApiModel(
        category = ApiCategory.AUTHENTICATION,
        api = Api.SIGN_IN,
        title = Res.string.sign_in,
        icon = UiIcon.Vector(Icons.Rounded.Lock),
        route = "/authentication/sign-in",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = AuthenticationRequest(
            email = "example@mail.com",
            password = "secret123"
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                responseBody = AuthenticationResponse(
                    success = true,
                    message = "Authenticated",
                    token = "jI2Kms.sd2Kns5.9w0asM"
                ).toPrettyJson()
            )
        )
    ),
    ApiModel(
        category = ApiCategory.AUTHENTICATION,
        api = Api.CHANGE_PASSWORD,
        title = Res.string.change_password,
        icon = UiIcon.Vector(Icons.Rounded.Lock),
        route = "/authentication/change-password",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = ChangePasswordRequest(
            email = "example@mail.com",
            oldPassword = "secret123",
            newPassword = "secret456"
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                responseBody = BasicResponse(
                    success = true,
                    message = "Password changed"
                ).toPrettyJson()
            )
        )
    ),

    ApiModel(
        category = ApiCategory.DATABASE,
        api = Api.GET_DATA,
        title = Res.string.get_data,
        icon = UiIcon.Resource(Res.drawable.database_24px),
        route = "/database/get",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = GetDataRequest(
            tableName = "user",
            withRelation = true
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                note = Res.string.relation_true_note,
                responseBody = DataResponse(
                    success = true,
                    message = "Query success",
                    data = listOf(
                        buildJsonObject { 
                            put("id", "1")
                            put("name", "John Doe")
                            putJsonObject("role_key") {
                                put("id", "1")
                                put("name", "USER")
                            }
                        }
                    )
                ).toPrettyJson()
            ),
            ResponseBodyModel(
                note = Res.string.relation_false_note,
                responseBody = DataResponse(
                    success = true,
                    message = "Query Success",
                    data = listOf(
                        buildJsonObject {
                            put("id", "1")
                            put("name", "John Doe")
                            put("role_key", "1")
                        }
                    )
                ).toPrettyJson()
            )
        )
    ),
    ApiModel(
        category = ApiCategory.DATABASE,
        api = Api.UPSERT_DATA,
        title = Res.string.upsert_data,
        icon = UiIcon.Resource(Res.drawable.database_24px),
        route = "/database/upsert",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = UpsertDataRequest(
            tableName = "user",
            data = listOf(
                buildJsonObject {
                    put("id", null)
                    put("name", "John Doe")
                }
            )
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                note = Res.string.upsert_data_note,
                responseBody = BasicResponse(
                    success = true,
                    message = "Upsert Success"
                ).toPrettyJson()
            )
        )
    ),
    ApiModel(
        category = ApiCategory.DATABASE,
        api = Api.DELETE_DATA,
        title = Res.string.delete_data,
        icon = UiIcon.Resource(Res.drawable.database_24px),
        route = "/database/delete",
        method = Res.string.method_post,
        requestHeader = listOf(
            Res.string.x_api_key
        ),
        requestBody = DeleteDataRequest(
            tableName = "user",
            columnName = "id",
            values = listOf(
                "1", "2"
            )
        ).toPrettyJson(),
        responseBody = listOf(
            ResponseBodyModel(
                note = Res.string.delete_data_note,
                responseBody = BasicResponse(
                    success = true,
                    message = "Upsert Success"
                ).toPrettyJson()
            )
        )
    ),
)