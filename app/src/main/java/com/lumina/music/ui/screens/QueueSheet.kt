package com.lumina.music.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.lumina.music.playback.QueueItem
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.motion.springClickable
import com.lumina.music.ui.util.asTrackLength
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(
    queue: List<QueueItem>,
    currentIndex: Int,
    onDismiss: () -> Unit,
    onPlayItem: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rowHeight = 70.dp
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    var dragIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val targetIndex = dragIndex?.let { start ->
        (start + (dragOffset / rowHeightPx).roundToInt()).coerceIn(0, queue.lastIndex.coerceAtLeast(0))
    }
    val itemKeys = remember(queue) {
        val seen = HashMap<Long, Int>()
        queue.map { item ->
            val occurrence = seen.merge(item.mediaId, 1, Int::plus) ?: 1
            "${item.mediaId}#$occurrence"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, bottom = 8.dp),
            ) {
                Text(
                    text = "Play queue",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${queue.size} tracks",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close queue")
                }
            }
            if (queue.isEmpty()) {
                Text(
                    text = "The queue is empty. Play something from your library.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                )
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                itemsIndexed(
                    items = queue,
                    key = { index, _ -> itemKeys[index] },
                ) { index, item ->
                    val dragging = dragIndex == index
                    val isTarget = dragIndex != null && targetIndex == index && !dragging
                    val highlighted = index == currentIndex
                    Surface(
                        color = when {
                            dragging -> MaterialTheme.colorScheme.surfaceContainerHighest
                            isTarget -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            highlighted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .then(
                                if (dragging) {
                                    Modifier
                                } else {
                                    Modifier.animateItem(
                                        placementSpec = spring(dampingRatio = 0.82f, stiffness = 480f),
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(140),
                                    )
                                },
                            )
                            .zIndex(if (dragging) 2f else 0f)
                            .graphicsLayer {
                                translationY = if (dragging) dragOffset else 0f
                                shadowElevation = if (dragging) 12.dp.toPx() else 0f
                            }
                            .height(rowHeight)
                            .clip(RoundedCornerShape(16.dp))
                            .pointerInput(index, queue.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragIndex = index
                                        dragOffset = 0f
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount.y
                                    },
                                    onDragEnd = {
                                        val start = dragIndex
                                        if (start != null) {
                                            val target = (start + (dragOffset / rowHeightPx).roundToInt())
                                                .coerceIn(0, queue.lastIndex.coerceAtLeast(0))
                                            if (target != start) onMove(start, target)
                                        }
                                        dragIndex = null
                                        dragOffset = 0f
                                    },
                                    onDragCancel = {
                                        dragIndex = null
                                        dragOffset = 0f
                                    },
                                )
                            },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .springClickable(pressedScale = 0.985f) { onPlayItem(index) }
                                .padding(start = 6.dp, end = 4.dp),
                        ) {
                            Icon(
                                Icons.Rounded.DragHandle,
                                contentDescription = "Drag to reorder",
                                tint = MaterialTheme.colorScheme.outlineVariant,
                            )
                            AlbumArt(
                                contentUri = item.artworkUri,
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(10.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = item.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (highlighted) {
                                Icon(
                                    Icons.Rounded.GraphicEq,
                                    contentDescription = "Now playing",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text(
                                    text = item.durationMs.asTrackLength(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onRemove(index) }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove from queue",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
