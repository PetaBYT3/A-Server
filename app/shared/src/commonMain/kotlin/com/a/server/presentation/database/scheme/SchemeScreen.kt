package com.a.server.presentation.database.scheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.a.server.domain.model.sqlite.Action
import com.a.server.domain.model.sqlite.FieldRole
import com.a.server.navigation.NavigationState
import com.a.server.presentation.database.scheme.component.TableCard
import com.a.server.presentation.ui.IconButtonGroupSplit
import com.a.server.presentation.ui.IconButtonGroupSplitDefaults
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DatabaseSchemeScreen(
    navigationState: NavigationState = koinInject(),
    viewModel: SchemeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Content(
        navigationState = navigationState,
        state = state,
        onAction = viewModel::onAction
    )
}

private enum class AnchorSide { LEFT, RIGHT }

@Composable
private fun Content(
    navigationState: NavigationState,
    state: SchemeState,
    onAction: (SchemeAction) -> Unit
) {
    val density = LocalDensity.current

    val worldWidthDp = 3200.dp
    val worldHeightDp = 2400.dp
    val worldWidthPx = with(density) { worldWidthDp.toPx() }
    val worldHeightPx = with(density) { worldHeightDp.toPx() }

    var viewPortSize by remember { mutableStateOf(IntSize.Zero) }
    var canvasPanOffset by remember { mutableStateOf(Offset.Zero) }
    var scale by remember { mutableFloatStateOf(1f) }

    val localPositions = remember { mutableStateMapOf<String, Offset>() }
    val localSizes = remember { mutableStateMapOf<String, IntSize>() }

    val minorGridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val majorGridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)

    val fieldOffsets = remember { mutableStateMapOf<Pair<String, String>, Pair<Float, Int>>() }
    val cableColor = MaterialTheme.colorScheme.primary
    val foreignCableColor = MaterialTheme.colorScheme.secondary

    LaunchedEffect(state.tables) {
        state.tables.fastForEachIndexed { index, item ->
            val name = item.table.name
            if (!localPositions.containsKey(name)) {
                localPositions[name] = if (item.table.position == Offset.Zero && index > 0) {
                    val col = index % 4
                    val row = index / 4
                    Offset(x = 80f + (col * 320f), y = 80f + (row * 260f))
                } else {
                    item.table.position
                }
            }
        }
        val activeNames = state.tables.map { it.table.name }.toSet()
        localPositions.keys.retainAll(activeNames)
        localSizes.keys.retainAll(activeNames)
    }

    fun clampCardPosition(pos: Offset, cardSize: IntSize): Offset {
        val maxX = (worldWidthPx - cardSize.width).coerceAtLeast(0f)
        val maxY = (worldHeightPx - cardSize.height).coerceAtLeast(0f)
        return Offset(
            x = pos.x.coerceIn(0f, maxX),
            y = pos.y.coerceIn(0f, maxY)
        )
    }

    fun clampCanvasPan(pan: Offset, currentScale: Float): Offset {
        val scaledWidth = worldWidthPx * currentScale
        val scaledHeight = worldHeightPx * currentScale
        val minX = -(scaledWidth - viewPortSize.width).coerceAtLeast(0f)
        val minY = -(scaledHeight - viewPortSize.height).coerceAtLeast(0f)
        return Offset(
            x = pan.x.coerceIn(minX, 0f),
            y = pan.y.coerceIn(minY, 0f)
        )
    }

    fun updateZoomFromCenter(newScale: Float) {
        val clampedScale = newScale.coerceIn(0.4f, 2.0f)
        val center = Offset(viewPortSize.width / 2f, viewPortSize.height / 2f)
        val newPan = (canvasPanOffset - center) * (clampedScale / scale) + center
        scale = clampedScale
        canvasPanOffset = clampCanvasPan(newPan, clampedScale)
    }

    fun anchorPoint(
        tableName: String,
        fieldName: String?,
        side: AnchorSide
    ): Offset? {
        val cardPos = localPositions[tableName] ?: return null
        val cardSize = localSizes[tableName] ?: return null
        val fieldInfo = fieldName?.let { fieldOffsets[tableName to it] }

        val centerY = if (fieldInfo != null) {
            cardPos.y + fieldInfo.first + (fieldInfo.second / 2f)
        } else {
            cardPos.y + (cardSize.height / 2f)
        }

        val x = when (side) {
            AnchorSide.LEFT -> cardPos.x
            AnchorSide.RIGHT -> cardPos.x + cardSize.width
        }

        return Offset(x = x, y = centerY)
    }

    fun buildRoundedOrthogonalPath(
        start: Offset,
        end: Offset,
        startSide: AnchorSide,
        endSide: AnchorSide,
        stubLength: Float,
        desiredRadius: Float
    ): Path {
        val startDirX = if (startSide == AnchorSide.RIGHT) 1f else -1f
        val endDirX = if (endSide == AnchorSide.RIGHT) 1f else -1f

        val p1 = Offset(start.x + startDirX * stubLength, start.y)
        val p4 = Offset(end.x + endDirX * stubLength, end.y)

        val midX = if (startDirX * (p4.x - p1.x) > 0f) {
            (p1.x + p4.x) / 2f
        } else {
            p1.x + startDirX * stubLength
        }

        val p2 = Offset(midX, p1.y)
        val p3 = Offset(midX, p4.y)

        val waypoints = listOf(start, p1, p2, p3, p4, end)

        return Path().apply {
            moveTo(waypoints.first().x, waypoints.first().y)

            for (i in 1 until waypoints.size - 1) {
                val prev = waypoints[i - 1]
                val curr = waypoints[i]
                val next = waypoints[i + 1]

                val v1x = curr.x - prev.x
                val v1y = curr.y - prev.y
                val v2x = next.x - curr.x
                val v2y = next.y - curr.y

                val len1 = kotlin.math.hypot(v1x, v1y)
                val len2 = kotlin.math.hypot(v2x, v2y)

                // Cegah sudut melengkung bertabrakan jika segmen pendek
                val r = minOf(desiredRadius, len1 / 2f, len2 / 2f)

                if (r > 0.5f && len1 > 0.5f && len2 > 0.5f) {
                    val cornerStart = Offset(
                        x = curr.x - (v1x / len1) * r,
                        y = curr.y - (v1y / len1) * r
                    )
                    val cornerEnd = Offset(
                        x = curr.x + (v2x / len2) * r,
                        y = curr.y + (v2y / len2) * r
                    )

                    lineTo(cornerStart.x, cornerStart.y)
                    quadraticTo(curr.x, curr.y, cornerEnd.x, cornerEnd.y)
                } else {
                    lineTo(curr.x, curr.y)
                }
            }

            val last = waypoints.last()
            lineTo(last.x, last.y)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Slider(
                modifier = Modifier
                    .fillMaxWidth(0.4f),
                value = scale,
                onValueChange = { updateZoomFromCenter(it) },
                valueRange = 0.4f..2.0f
            )
            Spacer(
                modifier = Modifier
                    .width(10.dp)
            )
            IconButtonGroupSplit {
                FilledTonalIconButton(
                    onClick = { updateZoomFromCenter(scale - 0.1f) },
                    shape = IconButtonGroupSplitDefaults.LeadingShape,
                    content = { Icon(Icons.Rounded.Remove, null) }
                )
                FilledTonalIconButton(
                    onClick = { updateZoomFromCenter(scale + 0.1f) },
                    shape = IconButtonGroupSplitDefaults.TrailingShape,
                    content = { Icon(Icons.Rounded.Add, null) }
                )
            }
        }
        Box(
            modifier = Modifier
                .padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
                .weight(1f)
                .border(
                    width = ListItemDefaults.SegmentedGap,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(15.dp))
                .clipToBounds()
                .onSizeChanged { viewPortSize = it }
                .pointerInput(worldWidthPx, worldHeightPx, viewPortSize) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val oldScale = scale
                        val newScale = (scale * zoom).coerceIn(0.4f, 2.0f)
                        val nextPan = (canvasPanOffset - centroid) * (newScale / oldScale) + centroid + pan
                        scale = newScale
                        canvasPanOffset = clampCanvasPan(nextPan, newScale)
                    }
                },
            contentAlignment = Alignment.TopStart
        ) {
            Box(
                modifier = Modifier
                    .wrapContentSize(unbounded = true, align = Alignment.TopStart)
                    .size(worldWidthDp, worldHeightDp)
                    .graphicsLayer {
                        translationX = canvasPanOffset.x
                        translationY = canvasPanOffset.y
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    val cellSize = 32.dp.toPx()
                    val minorStroke = 1.dp.toPx()
                    val majorStroke = 1.5.dp.toPx()

                    var colIndex = 0
                    var x = 0f
                    while (x <= size.width) {
                        val isMajor = colIndex % 4 == 0
                        drawLine(
                            color = if (isMajor) majorGridColor else minorGridColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = if (isMajor) majorStroke else minorStroke
                        )
                        x += cellSize
                        colIndex++
                    }
                    var rowIndex = 0
                    var y = 0f
                    while (y <= size.height) {
                        val isMajor = rowIndex % 4 == 0
                        drawLine(
                            color = if (isMajor) majorGridColor else minorGridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = if (isMajor) majorStroke else minorStroke
                        )
                        y += cellSize
                        rowIndex++
                    }

                    val stubLength = 24.dp.toPx()
                    val cornerRadius = 12.dp.toPx()

                    state.tables.fastForEach { sourceTable ->
                        val sourceTableName = sourceTable.table.name
                        sourceTable.fields.forEach { field ->
                            if (field.role != FieldRole.FOREIGN) return@forEach
                            val targetTableName = field.tableReference?.takeIf { it.isNotBlank() } ?: return@forEach
                            val targetColumnName = field.columnReference

                            val sourceCardPos = localPositions[sourceTableName] ?: return@forEach
                            val sourceCardSize = localSizes[sourceTableName] ?: IntSize.Zero
                            val targetCardPos = localPositions[targetTableName] ?: return@forEach
                            val targetCardSize = localSizes[targetTableName] ?: IntSize.Zero

                            val sourceCenterX = sourceCardPos.x + sourceCardSize.width / 2f
                            val targetCenterX = targetCardPos.x + targetCardSize.width / 2f

                            val (startSide, endSide) = if (sourceCenterX <= targetCenterX) {
                                AnchorSide.RIGHT to AnchorSide.LEFT
                            } else {
                                AnchorSide.LEFT to AnchorSide.RIGHT
                            }

                            val start = anchorPoint(sourceTableName, field.name, startSide) ?: return@forEach
                            val end = anchorPoint(targetTableName, targetColumnName, endSide) ?: return@forEach

                            val path = buildRoundedOrthogonalPath(
                                start = start,
                                end = end,
                                startSide = startSide,
                                endSide = endSide,
                                stubLength = stubLength,
                                desiredRadius = cornerRadius
                            )

                            val strokeColor = if (field.onDelete == Action.CASCADE) foreignCableColor else cableColor

                            drawPath(
                                path = path,
                                color = strokeColor,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            drawCircle(
                                color = strokeColor,
                                radius = 4.dp.toPx(),
                                center = start
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 4.dp.toPx(),
                                center = end
                            )
                        }
                    }
                }

                state.tables.fastForEach { tableWithFieldsModel ->
                    val tableName = tableWithFieldsModel.table.name
                    key(tableName) {
                        TableCard(
                            tableWithFieldsModel = tableWithFieldsModel,
                            positionProvider = {
                                localPositions[tableName] ?: tableWithFieldsModel.table.position
                            },
                            onDrag = { delta ->
                                val current = localPositions[tableName] ?: tableWithFieldsModel.table.position
                                val size = localSizes[tableName] ?: IntSize.Zero
                                localPositions[tableName] = clampCardPosition(current + delta, size)
                            },
                            onDragEnd = {
                                val finalPos = localPositions[tableName] ?: return@TableCard
                                onAction(
                                    SchemeAction.OnDragComplete(
                                        tableWithField = tableWithFieldsModel.copy(
                                            table = tableWithFieldsModel.table.copy(position = finalPos)
                                        )
                                    )
                                )
                            },
                            onSizeMeasured = { size ->
                                localSizes[tableName] = size
                            },
                            onFieldPositioned = { fieldName, topOffsetPx, heightPx ->
                                fieldOffsets[tableName to fieldName] = topOffsetPx to heightPx
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Content(
        navigationState = NavigationState(),
        state = SchemeState(),
        onAction = {}
    )
}