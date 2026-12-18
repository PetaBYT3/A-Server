package com.a.server.presentation.database.docs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Badge
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.body
import aserver.app.shared.generated.resources.header
import aserver.app.shared.generated.resources.relation_false
import aserver.app.shared.generated.resources.relation_true
import aserver.app.shared.generated.resources.request
import aserver.app.shared.generated.resources.response
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.core.util.toPrettyJson
import com.a.server.data.local.server.request.DeleteDataRequest
import com.a.server.data.local.server.request.GetDataRequest
import com.a.server.data.local.server.request.UpsertDataRequest
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.DataResponse
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.DocsItem
import com.a.server.presentation.ui.appBaseSegmentedListItemColor
import com.a.server.presentation.ui.appSegmentedListItemShape
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import ulid.ULID

@Composable
fun DatabaseDocumentationScreen(
    navigationState: NavigationState = koinInject()
) {
    Content()
}

@Composable
private fun Content() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item("getData") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 4),
                    content = { Text(text = "database/get") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = "POST") }
                        )
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(1, 4),
                    content = { Text(text = stringResource(Res.string.request)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.header),
                                content = stringResource(Res.string.x_api_key)
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = GetDataRequest(
                                    tableName = "user",
                                    withRelation = true
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(2, 4),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = DataResponse(
                                    success = true,
                                    message = "Query success",
                                    data = listOf(
                                        buildJsonObject {
                                            put("id", ULID.randomULID())
                                            put("username", "John Doe")
                                            putJsonObject("roleKey") {
                                                put("id", ULID.randomULID())
                                                put("name", "ADMIN")
                                            }
                                        },
                                        buildJsonObject {
                                            put("id", ULID.randomULID())
                                            put("username", "Jeffrey")
                                            putJsonObject("roleKey") {
                                                put("id", ULID.randomULID())
                                                put("name", "USER")
                                            }
                                        }
                                    )
                                ).toPrettyJson()
                            )
                        }
                    },
                    trailingContent = { Text(text = stringResource(Res.string.relation_true)) }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(3, 4),
                    content = { Text(text = stringResource(Res.string.body)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = DataResponse(
                                    success = true,
                                    message = "Query success",
                                    data = listOf(
                                        buildJsonObject {
                                            put("id", ULID.randomULID())
                                            put("username", "John Doe")
                                            put("roleKey", ULID.randomULID())
                                        },
                                        buildJsonObject {
                                            put("id", ULID.randomULID())
                                            put("username", "Jeffrey")
                                            put("roleKey", ULID.randomULID())
                                        }
                                    )
                                ).toPrettyJson()
                            )
                        }
                    },
                    trailingContent = { Text(text = stringResource(Res.string.relation_false)) }
                )
            }
        }
        item("upsertData") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "database/upsert") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = "POST") }
                        )
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(1, 3),
                    content = { Text(text = stringResource(Res.string.request)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.header),
                                content = stringResource(Res.string.x_api_key)
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = UpsertDataRequest(
                                    tableName = "user",
                                    data = listOf(
                                        buildJsonObject {
                                            put("id", null)
                                            put("username", "John Doe")
                                        },
                                        buildJsonObject {
                                            put("id", null)
                                            put("username", "Jeffrey")
                                        }
                                    )
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(2, 3),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = BasicResponse(
                                    success = true,
                                    message = "Upsert success"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
            }
        }
        item("deleteData") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "database/delete") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = "POST") }
                        )
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(1, 3),
                    content = { Text(text = stringResource(Res.string.request)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.header),
                                content = stringResource(Res.string.x_api_key)
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = DeleteDataRequest(
                                    tableName = "user",
                                    columnName = "id",
                                    values = buildList {
                                        repeat(3) {
                                            add(ULID.randomULID())
                                        }
                                    }
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(2, 3),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = BasicResponse(
                                    success = true,
                                    message = "3 Data deleted"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    Content()
}