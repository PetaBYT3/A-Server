package com.a.server.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach

@Composable
fun <T: Any> GenericStandardDropDownMenu(
    modifier: Modifier = Modifier,
    content: @Composable (expanded: Boolean, showDropDown: () -> Unit) -> Unit,
    items: List<T>,
    itemContent: @Composable (item: T, dismissDropDown: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val show: () -> Unit = { expanded = true }
    val dismiss: () -> Unit = { expanded = false }

    Box(
        modifier = modifier
    ) {
        content(expanded, show)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.fastForEach { item ->
                itemContent(item, dismiss)
            }
        }
    }
}

@Composable
fun <T: Any> GenericExposedDropDownMenu(
    modifier: Modifier = Modifier,
    content: @Composable (ExposedDropdownMenuBoxScope.(expanded: Boolean, showDropDown: () -> Unit) -> Unit),
    items: List<T>,
    itemContent: @Composable (ExposedDropdownMenuBoxScope.(item: T, dismissDropDown: () -> Unit) -> Unit),
) {
    var expanded by remember { mutableStateOf(false) }
    val show: () -> Unit = { expanded = true }
    val dismiss: () -> Unit = { expanded = false }

    Box(
        modifier = modifier
    ) {
        ExposedDropdownMenuBox(
            modifier = Modifier,
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            content(this, expanded, show)
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(27.dp),
                tonalElevation = 3.dp,
                content = {
                    items.fastForEach { item ->
                        itemContent(item, dismiss)
                    }
                }
            )
        }
    }
}

@Composable
fun GenericExposedDropDownMenuItem(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit,
    text: String
) {
    DropdownMenuItem(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(CircleShape)
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    Color.Transparent
                }
            ),
        onClick = onClick,
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    )
}