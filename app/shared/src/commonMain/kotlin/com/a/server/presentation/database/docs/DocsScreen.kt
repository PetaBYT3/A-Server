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
import aserver.app.shared.generated.resources.note
import aserver.app.shared.generated.resources.request
import aserver.app.shared.generated.resources.response
import com.a.server.core.util.toPrettyJson
import com.a.server.navigation.NavigationState
import com.a.server.presentation.database.docs.component.BasicResponse
import com.a.server.presentation.database.docs.component.DeleteRequest
import com.a.server.presentation.database.docs.component.ExampleData
import com.a.server.presentation.database.docs.component.RequestDataVisual
import com.a.server.presentation.database.docs.component.ResponseDataVisual
import com.a.server.presentation.database.docs.component.UpsertRequest
import com.a.server.presentation.ui.DocsItem
import com.a.server.presentation.ui.appSegmentedListItemColors
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun DatabaseDocumentationScreen(
    navigationState: NavigationState = koinInject()
) {
    Content()
}

@Composable
private fun Content() {
    val basicResponse = BasicResponse(
        success = "boolean",
        message = "string"
    ).toPrettyJson()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item("getData") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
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
                    colors = appSegmentedListItemColors(),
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
                                content = "API-Key: <API_KEY>"
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = RequestDataVisual(
                                    tableName = "string",
                                    withRelation = "boolean"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
                    shapes = appSegmentedListItemShape(2, 4),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = ResponseDataVisual(
                                    success = "boolean",
                                    message = "string",
                                    data = "[ ]"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
                    shapes = appSegmentedListItemShape(3, 4),
                    content = { Text(text = stringResource(Res.string.note)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {

                        }
                    }
                )
            }
        }
        item("upsertData") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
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
                    colors = appSegmentedListItemColors(),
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
                                content = "API-Key: <API_KEY>"
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = UpsertRequest(
                                    tableName = "string",
                                    data = listOf(
                                        ExampleData(
                                            id = "auto generated",
                                            name = "string"
                                        )
                                    )
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
                    shapes = appSegmentedListItemShape(2, 3),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = basicResponse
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
                    colors = appSegmentedListItemColors(),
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
                    colors = appSegmentedListItemColors(),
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
                                content = "API-Key: <API_KEY>"
                            )
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = DeleteRequest(
                                    tableName = "string",
                                    columnName = "string",
                                    values = listOf("string")
                                ).toPrettyJson()
                            )
                        }
                    }
                )
                SegmentedListItem(
                    colors = appSegmentedListItemColors(),
                    shapes = appSegmentedListItemShape(2, 3),
                    content = { Text(text = stringResource(Res.string.response)) },
                    supportingContent = {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp),
                        ) {
                            DocsItem(
                                title = stringResource(Res.string.body),
                                content = basicResponse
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