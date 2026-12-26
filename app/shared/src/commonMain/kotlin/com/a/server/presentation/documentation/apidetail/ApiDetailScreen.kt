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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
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
import androidx.compose.ui.util.fastForEachIndexed
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.authenticate
import aserver.app.shared.generated.resources.authorization
import aserver.app.shared.generated.resources.method_get
import aserver.app.shared.generated.resources.note
import aserver.app.shared.generated.resources.request_body
import aserver.app.shared.generated.resources.request_header
import aserver.app.shared.generated.resources.response_body
import aserver.app.shared.generated.resources.x_api_key
import com.a.server.data.local.server.response.CurrentResponse
import com.a.server.data.mapper.toPrettyJson
import com.a.server.domain.model.documentation.Api
import com.a.server.domain.model.documentation.ApiCategory
import com.a.server.domain.model.documentation.ApiModel
import com.a.server.domain.model.documentation.RequestResponseModel
import com.a.server.domain.model.documentation.RequestSection
import com.a.server.domain.model.documentation.ResponseSection
import com.a.server.presentation.ui.appPrimaryCardColor
import com.a.server.presentation.ui.appSegmentedListItemColorBase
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier
                .height(55.dp)
                .padding(start = 15.dp, end = 15.dp),
            colors = appPrimaryCardColor()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 11.5.dp, end = 11.5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    content = { Text(text = state.api.method) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            itemsIndexed(
                items = state.api.requests,
                key = { _, _ -> ULID.randomULID() }
            ) { index, requestResponseModel ->
                Column(
                    modifier = Modifier
                        .animateItem(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    val existSection = buildList {
                        add(RequestSection.HEADER)
                        if (requestResponseModel.body != null) {
                            add(RequestSection.BODY)
                        }
                        if (requestResponseModel.note != null) {
                            add(RequestSection.NOTE)
                        }
                    }

                    existSection.fastForEachIndexed { index, section ->
                        when (section) {
                            RequestSection.HEADER -> {
                                SegmentedListItem(
                                    colors = appSegmentedListItemColorBase(),
                                    shapes = appSegmentedListItemShape(index, existSection.size),
                                    content = { Text(text = stringResource(Res.string.request_header)) },
                                    supportingContent = {
                                        Column {
                                            requestResponseModel.header.fastForEach { header ->
                                                Text(text = header)
                                            }
                                        }
                                    }
                                )
                            }
                            RequestSection.BODY -> {
                                SegmentedListItem(
                                    colors = appSegmentedListItemColorBase(),
                                    shapes = appSegmentedListItemShape(index, existSection.size),
                                    content = { Text(text = stringResource(Res.string.request_body)) },
                                    supportingContent = { Text(text = requestResponseModel.body.orEmpty()) }
                                )
                            }
                            RequestSection.NOTE -> {
                                SegmentedListItem(
                                    colors = appSegmentedListItemColorBase(),
                                    shapes = appSegmentedListItemShape(index, existSection.size),
                                    content = { Text(text = stringResource(Res.string.note)) },
                                    supportingContent = { Text(text = requestResponseModel.note.orEmpty()) }
                                )
                            }
                        }
                    }
                }
            }
            itemsIndexed(
                items = state.api.responses,
                key = { _, _ -> ULID.randomULID() }
            ) { index, requestResponseModel ->
                Column(
                    modifier = Modifier
                        .animateItem(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    val existSection = buildList {
                        add(ResponseSection.BODY)
                        if (requestResponseModel.note != null) {
                            add(ResponseSection.NOTE)
                        }
                    }

                    existSection.fastForEachIndexed { index, section ->
                        when (section) {
                            ResponseSection.BODY -> {
                                SegmentedListItem(
                                    colors = appSegmentedListItemColorBase(),
                                    shapes = appSegmentedListItemShape(index, existSection.size),
                                    content = { Text(text = stringResource(Res.string.response_body)) },
                                    supportingContent = { Text(text = requestResponseModel.body.orEmpty()) }
                                )
                            }
                            ResponseSection.NOTE -> {
                                SegmentedListItem(
                                    colors = appSegmentedListItemColorBase(),
                                    shapes = appSegmentedListItemShape(index, existSection.size),
                                    content = { Text(text = stringResource(Res.string.note)) },
                                    supportingContent = { Text(text = requestResponseModel.note.orEmpty()) }
                                )
                            }
                        }
                    }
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
                title = stringResource(Res.string.authenticate),
                icon = UiIcon.Vector(Icons.Rounded.Lock),
                route = "/authentication/current",
                method = stringResource(Res.string.method_get),
                requests = listOf(
                    RequestResponseModel(
                        header = listOf(
                            stringResource(Res.string.x_api_key),
                            stringResource(Res.string.authorization)
                        )
                    )
                ),
                responses = listOf(
                    RequestResponseModel(
                        body = CurrentResponse(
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