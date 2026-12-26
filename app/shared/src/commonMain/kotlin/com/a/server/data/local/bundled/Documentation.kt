package com.a.server.data.local.bundled

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storage
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.authenticate
import aserver.app.shared.generated.resources.authorization
import aserver.app.shared.generated.resources.change_password
import aserver.app.shared.generated.resources.database_24px
import aserver.app.shared.generated.resources.delete_data
import aserver.app.shared.generated.resources.delete_data_note
import aserver.app.shared.generated.resources.delete_file
import aserver.app.shared.generated.resources.download_file
import aserver.app.shared.generated.resources.get_data
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.method_post
import aserver.app.shared.generated.resources.relation_false_note
import aserver.app.shared.generated.resources.relation_true_note
import aserver.app.shared.generated.resources.run_sql
import aserver.app.shared.generated.resources.sign_in
import aserver.app.shared.generated.resources.sign_up
import aserver.app.shared.generated.resources.upload_file
import aserver.app.shared.generated.resources.upsert_data
import aserver.app.shared.generated.resources.upsert_data_note
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.request.ChangePasswordRequest
import com.a.server.data.local.server.request.DeleteDataRequest
import com.a.server.data.local.server.request.DeleteFileRequest
import com.a.server.data.local.server.request.DownloadFileRequest
import com.a.server.data.local.server.request.GetDataRequest
import com.a.server.data.local.server.request.RunSqlRequest
import com.a.server.data.local.server.request.UploadFileRequest
import com.a.server.data.local.server.request.UpsertDataRequest
import com.a.server.data.local.server.response.AuthenticationResponse
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.data.local.server.response.DataResponse
import com.a.server.data.mapper.toPrettyJson
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiCategory
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.model.documentation.RequestResponseModel
import com.a.server.presentation.util.UiIcon
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single

@Single
class Documentation {

    suspend fun getApis(): List<ApiModel> {
        return listOf(
            ApiModel(
                category = ApiCategory.AUTHENTICATION,
                api = Api.CURRENT,
                title = getString(Res.string.authenticate),
                icon = UiIcon.Vector(Icons.Rounded.Lock),
                route = "/authentication/current",
                method = getString(Res.string.method_get),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(
                            getString(Res.string.x_api_key),
                            getString(Res.string.authorization)
                        )
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = CurrentResponse(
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
                title = getString(Res.string.sign_up),
                icon = UiIcon.Vector(Icons.Rounded.Lock),
                route = "/authentication/sign-up",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = AuthenticationRequest(
                            email = "example@mail.com",
                            password = "secret123"
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = AuthenticationResponse(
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
                title = getString(Res.string.sign_in),
                icon = UiIcon.Vector(Icons.Rounded.Lock),
                route = "/authentication/sign-in",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = AuthenticationRequest(
                            email = "example@mail.com",
                            password = "secret123"
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = AuthenticationResponse(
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
                title = getString(Res.string.change_password),
                icon = UiIcon.Vector(Icons.Rounded.Lock),
                route = "/authentication/change-password",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = ChangePasswordRequest(
                            email = "example@mail.com",
                            oldPassword = "secret123",
                            newPassword = "secret456"
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = BasicResponse(
                            success = true,
                            message = "Password changed"
                        ).toPrettyJson()
                    )
                )
            ),

            ApiModel(
                category = ApiCategory.DATABASE,
                api = Api.GET_DATA,
                title = getString(Res.string.get_data),
                icon = UiIcon.Resource(Res.drawable.database_24px),
                route = "/database/get",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = GetDataRequest(
                            tableName = "user",
                            withRelation = true
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        note = getString(Res.string.relation_true_note),
                        body = DataResponse(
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
                    RequestResponseModel(
                        note = getString(Res.string.relation_false_note),
                        body = DataResponse(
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
                title = getString(Res.string.upsert_data),
                icon = UiIcon.Resource(Res.drawable.database_24px),
                route = "/database/upsert",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        note = getString(Res.string.upsert_data_note),
                        header = listOf(getString(Res.string.x_api_key)),
                        body = UpsertDataRequest(
                            tableName = "user",
                            data = listOf(
                                buildJsonObject {
                                    put("id", null)
                                    put("name", "John Doe")
                                }
                            )
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = BasicResponse(
                            success = true,
                            message = "Upsert Success"
                        ).toPrettyJson()
                    )
                )
            ),
            ApiModel(
                category = ApiCategory.DATABASE,
                api = Api.DELETE_DATA,
                title = getString(Res.string.delete_data),
                icon = UiIcon.Resource(Res.drawable.database_24px),
                route = "/database/delete",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        note = getString(Res.string.delete_data_note),
                        header = listOf(getString(Res.string.x_api_key)),
                        body = DeleteDataRequest(
                            tableName = "user",
                            columnName = "id",
                            values = listOf(
                                "1", "2"
                            )
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = BasicResponse(
                            success = true,
                            message = "Upsert Success"
                        ).toPrettyJson()
                    )
                )
            ),
            ApiModel(
                category = ApiCategory.DATABASE,
                api = Api.RUN_SQL,
                title = getString(Res.string.run_sql),
                icon = UiIcon.Resource(Res.drawable.database_24px),
                route = "/database/run",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = RunSqlRequest(
                            query = "SELECT * FROM `user` WHERE `name` = John Doe"
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = DataResponse(
                            success = true,
                            message = "Run success",
                            data = listOf(
                                buildJsonObject {
                                    put("id", "1")
                                    put("name", "John Doe")
                                }
                            )
                        ).toPrettyJson()
                    )
                )
            ),

            ApiModel(
                category = ApiCategory.STORAGE,
                api = Api.DOWNLOAD_FILE,
                title = getString(Res.string.download_file),
                icon = UiIcon.Vector(Icons.Rounded.Storage),
                route = "/storage/download",
                method = getString(Res.string.method_get),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = DownloadFileRequest(
                            folderName = "Image",
                            fileName = "1.png"
                        ).toPrettyJson()
                    )
                )
            ),
            ApiModel(
                category = ApiCategory.STORAGE,
                api = Api.UPLOAD_FILE,
                title = getString(Res.string.upload_file),
                icon = UiIcon.Vector(Icons.Rounded.Storage),
                route = "/storage/upload",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = UploadFileRequest(
                            folderName = "Image",
                            fileName = "1.png"
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = BasicResponse(
                            success = true,
                            message = "File uploaded"
                        ).toPrettyJson()
                    )
                )
            ),
            ApiModel(
                category = ApiCategory.STORAGE,
                api = Api.DELETE_FILE,
                title = getString(Res.string.delete_file),
                icon = UiIcon.Vector(Icons.Rounded.Storage),
                route = "/storage/delete",
                method = getString(Res.string.method_post),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(getString(Res.string.x_api_key)),
                        body = DeleteFileRequest(
                            folderName = "Images",
                            files = listOf("1.png", "2.svg", "3.jpg")
                        ).toPrettyJson()
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = BasicResponse(
                            success = true,
                            message = "File uploaded"
                        ).toPrettyJson()
                    )
                )
            ),
        )
    }

}