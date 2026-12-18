package com.a.server.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun appBaseSegmentedListItemColor(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh
): ListItemColors {
    return ListItemDefaults.segmentedColors(
        containerColor = containerColor
    )
}

@Composable
fun appHighSegmentedListItemColor(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
): ListItemColors {
    return ListItemDefaults.segmentedColors(
        containerColor = containerColor
    )
}

@Composable
fun appSegmentedListItemShape(
    index: Int,
    count: Int
): ListItemShapes {
    return ListItemDefaults.segmentedShapes(
        index = index,
        count = count
    )
}

@Composable
fun DocsItem(
    modifier: Modifier = Modifier,
    title: String,
    content: String
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            text = title,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}