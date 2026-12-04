package com.a.server.presentation.database.scheme.component

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.domain.model.sqlite.TableModel
import com.a.server.domain.model.sqlite.TableWithFieldsModel
import kotlin.math.roundToInt

@Composable
fun TableCard(
    tableWithFieldsModel: TableWithFieldsModel,
    positionProvider: () -> Offset,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onSizeMeasured: (IntSize) -> Unit,
    onFieldPositioned: (fieldName: String, topOffsetPx: Float, heightPx: Int) -> Unit
) {
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnFieldPositioned by rememberUpdatedState(onFieldPositioned)
    var cardLayoutCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Column(
        modifier = Modifier
            .offset {
                val pos = positionProvider()
                IntOffset(pos.x.roundToInt(), pos.y.roundToInt())
            }
            .width(240.dp)
            .onSizeChanged { onSizeMeasured(it) }
            .onGloballyPositioned { cardLayoutCoordinates = it }
            .pointerInput(tableWithFieldsModel.table.name) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentOnDrag(dragAmount)
                    },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragEnd() }
                )
            },
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        SegmentedListItem(
            colors = ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            shapes = ListItemDefaults.segmentedShapes(
                index = 0,
                count = 2
            ),
            content = { Text(text = tableWithFieldsModel.table.name) }
        )
        SegmentedListItem(
            colors = ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            shapes = ListItemDefaults.segmentedShapes(
                index = 1,
                count = 2
            ),
            content = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    tableWithFieldsModel.fields.fastForEachIndexed { _, fieldModel ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp, bottom = 5.dp)
                                .onGloballyPositioned { fieldCoords ->
                                    val rootCoords = cardLayoutCoordinates ?: return@onGloballyPositioned
                                    if (!rootCoords.isAttached || !fieldCoords.isAttached) return@onGloballyPositioned
                                    val posInCard = rootCoords.localPositionOf(fieldCoords, Offset.Zero)
                                    currentOnFieldPositioned(
                                        fieldModel.name,
                                        posInCard.y,
                                        fieldCoords.size.height
                                    )
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = fieldModel.name)
                            Spacer(modifier = Modifier.weight(1f))
                            if (fieldModel.role == FieldRole.PRIMARY || fieldModel.role == FieldRole.FOREIGN) {
                                Text(text = fieldModel.role.name)
                            }
                            Text(text = fieldModel.type.name)
                        }
                    }
                }
            }
        )
    }
}

@Composable
@Preview
private fun Preview() {
    TableCard(
        tableWithFieldsModel = TableWithFieldsModel(
            table = TableModel(
                name = "hero_table",
                position = Offset(0f, 0f)
            ),
            fields = emptyList()
        ),
        positionProvider = { Offset(0f, 0f) },
        onDrag = {},
        onDragEnd = {},
        onSizeMeasured = {},
        onFieldPositioned = { _, _, _ -> }
    )
}