package com.a.server.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

object IconButtonGroupSplitDefaults {
    val LeadingShape = RoundedCornerShape(
        topStart = 50f,
        topEnd = 7.5f,
        bottomStart = 50f,
        bottomEnd = 7.5f
    )

    val InnerShape = RoundedCornerShape(
        topStart = 7.5f,
        topEnd = 7.5f,
        bottomStart = 7.5f,
        bottomEnd = 7.5f
    )

    val TrailingShape = RoundedCornerShape(
        topStart = 7.5f,
        topEnd = 50f,
        bottomStart = 7.5f,
        bottomEnd = 50f
    )
}

@Composable
fun IconButtonGroupSplit(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50f)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides 0.dp
        ) {
            content()
        }
    }
}

@Composable
@Preview
private fun Preview() {
    IconButtonGroupSplit {
        FilledIconButton(
            onClick = {},
            shape = IconButtonGroupSplitDefaults.LeadingShape,
            content = { Icon(Icons.Rounded.Search, null) }
        )
        FilledIconButton(
            onClick = {},
            shape = IconButtonGroupSplitDefaults.InnerShape,
            content = { Icon(Icons.Rounded.Search, null) }
        )
        FilledIconButton(
            onClick = {},
            shape = IconButtonGroupSplitDefaults.TrailingShape,
            content = { Icon(Icons.Rounded.Search, null) }
        )
    }
}