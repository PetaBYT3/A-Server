package com.a.server.presentation.documentation.apidetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.authenticate
import aserver.app.shared.generated.resources.authorization
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.not_available
import aserver.app.shared.generated.resources.note
import aserver.app.shared.generated.resources.request_body
import aserver.app.shared.generated.resources.request_header
import aserver.app.shared.generated.resources.response_body
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.core.util.toPrettyJson
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiCategory
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.model.documentation.ResponseBodyModel
import com.a.server.presentation.ui.appBaseSegmentedListItemColor
import com.a.server.presentation.ui.appSegmentedListItemShape
import com.a.server.presentation.util.UiIcon
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ulid.ULID

@Composable
fun ApiDetailScreen(
    api: Api,
    viewModel: ApiDetailViewModel = koinViewModel(
        parameters = {
            parametersOf(api)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Content(
        state = state
    )
}

@Composable
private fun Content(
    state: ApiDetailState
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .height(48.5.dp)
                .padding(start = 15.dp, end = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Link, null)
            Text(
                text = state.api.route,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(
                modifier = Modifier
                    .weight(1f)
            )
            Badge(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                content = { Text(text = stringResource(state.api.method)) }
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item("requestItem") {
                Column(
                    modifier = Modifier
                        .animateItem(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    SegmentedListItem(
                        colors = appBaseSegmentedListItemColor(),
                        shapes = appSegmentedListItemShape(0, 2),
                        content = { Text(text = stringResource(Res.string.request_header)) },
                        supportingContent = {
                            Column {
                                state.api.requestHeader.fastForEach { header ->
                                    Text(text = stringResource(header))
                                }
                            }
                        }
                    )
                    SegmentedListItem(
                        colors = appBaseSegmentedListItemColor(),
                        shapes = appSegmentedListItemShape(1, 2),
                        content = { Text(text = stringResource(Res.string.request_body)) },
                        supportingContent = {
                            Text(text = state.api.requestBody ?: stringResource(Res.string.not_available))
                        }
                    )
                }
            }
            itemsIndexed(
                items = state.api.responseBody,
                key = { _, _ -> ULID.randomULID() }
            ) { index, responseBody ->
                Column(
                    modifier = Modifier
                        .animateItem(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    if (responseBody.note != null) {
                        SegmentedListItem(
                            colors = appBaseSegmentedListItemColor(),
                            shapes = appSegmentedListItemShape(0, 2),
                            content = { Text(text = stringResource(Res.string.note)) },
                            supportingContent = { Text(text = stringResource(responseBody.note)) }
                        )
                    }
                    SegmentedListItem(
                        colors = appBaseSegmentedListItemColor(),
                        shapes = appSegmentedListItemShape(
                            index = if (responseBody.note != null) 1 else 0,
                            count = if (responseBody.note != null) 2 else 1
                        ),
                        content = { Text(text = stringResource(Res.string.response_body)) },
                        supportingContent = { Text(text = responseBody.responseBody) }
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    Content(
        state = ApiDetailState(
            api = ApiModel(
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
                            id = "132",
                            email = "example@mail.com"
                        ).toPrettyJson()
                    )
                )
            )
        )
    )
}