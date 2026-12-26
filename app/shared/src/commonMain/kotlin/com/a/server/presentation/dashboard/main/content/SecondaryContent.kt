package com.a.server.presentation.dashboard.main.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.api_call_log
import aserver.app.shared.generated.resources.empty
import com.a.server.data.mapper.toFormattedDateTime
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.presentation.dashboard.main.MainAction
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.appPrimaryCardColor
import com.a.server.presentation.ui.appSegmentedListItemColorBase
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource

fun LazyListScope.secondaryContent(
    calls: List<CallModel>,
    onAction: (MainAction) -> Unit
) {
    stickyHeader {
        Box(
            modifier = Modifier
                .height(65.dp)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                modifier = Modifier
                    .height(55.dp),
                colors = appPrimaryCardColor()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 15.dp, end = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.api_call_log),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                    )
                    IconButton(
                        onClick = { onAction(MainAction.ClearCallLog) },
                        content = { Icon(Icons.Rounded.Delete, null) },
                        enabled = calls.isNotEmpty()
                    )
                }
            }
        }
    }
    if (calls.isEmpty()) {
        item("isCallsEmpty") {
            MessageCard(
                modifier = Modifier,
                icon = Icons.Rounded.QuestionMark,
                title = stringResource(Res.string.empty)
            )
        }
        return
    }
    itemsIndexed(
        items = calls,
        key = { _, cellModel -> cellModel.id }
    ) { index, callModel ->
        SegmentedListItem(
            modifier = Modifier
                .animateItem(),
            colors = appSegmentedListItemColorBase(),
            shapes = appSegmentedListItemShape(index, calls.size),
            overlineContent = {
                Text(
                    text = "${callModel.method} • ${callModel.timeStamp}"
                )
            },
            content = {
                Text(
                    text = "${callModel.statusCode} ${callModel.statusValue}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Text(
                    text = callModel.route,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingContent = {
                IconButton(
                    onClick = { onAction(MainAction.DeleteCallLog(callModel.id)) },
                    content = { Icon(Icons.Rounded.Remove, null) }
                )
            }
        )
    }
}

@Composable
@Preview
private fun Preview() {
    LazyColumn() {
        secondaryContent(
            calls = listOf(
                CallModel(
                    id = "1",
                    route = "/authentication/current",
                    method = "POST",
                    statusCode = "200",
                    statusValue = "OK",
                    timeStamp = 123912840124.toFormattedDateTime()
                )
            ),
            onAction = {}
        )
    }
}