package com.a.server.presentation.authentication.docs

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
import aserver.app.shared.generated.resources.authorization
import aserver.app.shared.generated.resources.body
import aserver.app.shared.generated.resources.header
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.method_post
import aserver.app.shared.generated.resources.request
import aserver.app.shared.generated.resources.response
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.core.util.toPrettyJson
import com.a.server.data.local.server.request.AuthenticationRequest
import com.a.server.data.local.server.request.ChangePasswordRequest
import com.a.server.data.local.server.response.AuthenticationResponse
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.DocsItem
import com.a.server.presentation.ui.appBaseSegmentedListItemColor
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import ulid.ULID

@Composable
fun AuthenticationDocsScreen(
    navigationState: NavigationState = koinInject(),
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
        item("current") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "/authenctication/current") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = stringResource(Res.string.method_get)) }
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
                                content = buildString {
                                    append(stringResource(Res.string.x_api_key))
                                    append("\n")
                                    append(stringResource(Res.string.authorization))
                                }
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
                                content = CurrentResponse(
                                    success = true,
                                    message = "Authenticated",
                                    id = ULID.randomULID(),
                                    email = "example@mail.com"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
            }
        }
        item("signIn") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "/authenctication/signin") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = stringResource(Res.string.method_post)) }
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
                                content = AuthenticationRequest(
                                    email = "example@mail.com",
                                    password = "password123"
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
                                content = AuthenticationResponse(
                                    success = true,
                                    message = "Sign in success",
                                    token = "jwt.token.example"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
            }
        }
        item("signUp") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "/authenctication/signup") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = stringResource(Res.string.method_post)) }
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
                                content = AuthenticationRequest(
                                    email = "example@mail.com",
                                    password = "password123"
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
                                content = AuthenticationResponse(
                                    success = true,
                                    message = "string",
                                    token = "jwt.token.example"
                                ).toPrettyJson()
                            )
                        }
                    }
                )
            }
        }
        item("changePassword") {
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    colors = appBaseSegmentedListItemColor(),
                    shapes = appSegmentedListItemShape(0, 3),
                    content = { Text(text = "/authenctication/change-password") },
                    trailingContent = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            content = { Text(text = stringResource(Res.string.method_post)) }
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
                                content = ChangePasswordRequest(
                                    email = "example@mail.com",
                                    oldPassword = "oldPassword123",
                                    newPassword = "newPassword123"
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
                                    message = "Password changed"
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
@Preview(showBackground = true)
private fun Preview() {
    Content()
}