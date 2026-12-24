package com.a.server.presentation.storage.filelist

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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aserver.app.shared.generated.resources.Res
import aserver.app.shared.generated.resources.empty
import aserver.app.shared.generated.resources.error
import com.a.server.navigation.NavigationState
import com.a.server.presentation.ui.CenterContainedLoadingIndicator
import com.a.server.presentation.ui.MessageCard
import com.a.server.presentation.ui.appPrimaryCardColor
import com.a.server.presentation.ui.appSegmentedListItemColorBase
import com.a.server.presentation.ui.appSegmentedListItemShape
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FileListScreen(
    folderName: String,
    navigationState: NavigationState = koinInject(),
    viewModel: FileListViewModel = koinViewModel(
        parameters = {
            parametersOf(folderName)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Content(
        folderName = folderName,
        navigationState = navigationState,
        state = state,
        onAction = onAction
    )

    FileListDialog(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun Content(
    folderName: String,
    navigationState: NavigationState,
    state: FileListState,
    onAction: (FileListAction) -> Unit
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
                    text = folderName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )
                IconButton(
                    enabled = state.files.isNotEmpty(),
                    onClick = { onAction(FileListAction.ToggleDeleteAllFileDialog) },
                    content = { Icon(Icons.Rounded.Delete, null) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            if (state.isFilesLoading) {
                item("isFileListLoading") {
                    CenterContainedLoadingIndicator(
                        modifier = Modifier
                            .animateItem()
                    )
                }
                return@LazyColumn
            }
            if (state.isFilesError != null) {
                item("isFileListError") {
                    MessageCard(
                        modifier = Modifier,
                        icon = Icons.Rounded.Warning,
                        title = stringResource(Res.string.error),
                        message = state.isFilesError
                    )
                }
                return@LazyColumn
            }
            if (state.files.isEmpty()) {
                item("isFileListEmpty") {
                    MessageCard(
                        modifier = Modifier,
                        icon = Icons.Rounded.QuestionMark,
                        title = stringResource(Res.string.empty),
                    )
                }
                return@LazyColumn
            }
            itemsIndexed(
                items = state.files,
                key = { _, fileModel -> fileModel.absolutePath }
            ) { index, fileModel ->
                SegmentedListItem(
                    modifier = Modifier
                        .animateItem(),
                    colors = appSegmentedListItemColorBase(),
                    shapes = appSegmentedListItemShape(index, state.files.size),
                    leadingContent = {
                        Icon(Icons.Rounded.InsertDriveFile, null)
                    },
                    content = {
                        Text(
                            text = fileModel.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingContent = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = fileModel.size)
                            IconButton(
                                onClick = {
                                    onAction(FileListAction.ToggleDeleteFileDialog(fileModel))
                                },
                                content = { Icon(Icons.Rounded.Delete, null) }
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
    Content(
        folderName = "",
        navigationState = NavigationState(),
        state = FileListState(
            isFilesLoading = false
        ),
        onAction = {}
    )
}