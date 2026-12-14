package com.lumina.music.ui.screens

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(
    queue: List<QueueItem>,
    currentIndex: Int,
    isFavorite: Boolean,
    shuffle: Boolean,
    repeatMode: Int,
    onToggleFavorite: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onRadio: () -> Unit,
    onDismiss: () -> Unit,
    onPlayItem: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var locked by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val rowHeight = 72.dp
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
    val current = queue.getOrNull(currentIndex)
    val totalMs = queue.sumOf { it.durationMs }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth()) {
            // Header: thumbnail + info + circular actions.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                AlbumArt(
                    contentUri = current?.artworkUri,
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Continue playing",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = current?.let { "${it.title} · ${it.artist}" } ?: "Queue is empty",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                CircleAction(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) EchoIcons.HeartFilled else EchoIcons.Heart,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                CircleAction(onClick = { locked = !locked }) {
                    Icon(
                        if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = if (locked) "Unlock queue" else "Lock queue",
                        tint = if (locked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Box {
                    CircleAction(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Queue menu", modifier = Modifier.size(19.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Start radio from this queue") },
                            onClick = {
                                menuOpen = false
                                onRadio()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (locked) "Unlock reordering" else "Lock reordering") },
                            onClick = {
                                menuOpen = false
                                locked = !locked
                            },
                        )
                    }
                }
            }

            // 3-segment connected action row.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                SegmentPill(
                    icon = EchoIcons.Shuffle,
                    label = "Shuffle",
                    active = shuffle,
                    onClick = onShuffle,
                    modifier = Modifier.weight(1f),
                )
                SegmentPill(
                    icon = if (repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) {
                        EchoIcons.RepeatOne
                    } else {
                        EchoIcons.Repeat
                    },
                    label = when (repeatMode) {
                        androidx.media3.common.Player.REPEAT_MODE_ONE -> "One"
                        androidx.media3.common.Player.REPEAT_MODE_ALL -> "All"
                        else -> "Repeat"
                    },
                    active = repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF,
                    onClick = onRepeat,
                    modifier = Modifier.weight(1f),
                )
                SegmentPill(
                    icon = EchoIcons.Radio,
                    label = "Radio",
                    active = false,
                    onClick = onRadio,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "${queue.size} songs • ${totalMs.asTrackLength()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (queue.isNotEmpty()) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .springClickable(pressedScale = 0.94f) {
                                queue.indices.reversed().forEach(onRemove)
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 32.dp),
            ) {
                itemsIndexed(
                    items = queue,
                    key = { index, _ -> itemKeys[index] },
                    contentType = { _, _ -> "queue-row" },
                ) { index, item ->
                    val dragging = dragIndex == index
                    val isTarget = dragIndex != null && targetIndex == index && !dragging
                    val active = index == currentIndex
                    Surface(
                        color = when {
                            dragging -> MaterialTheme.colorScheme.surfaceContainerHighest
                            isTarget -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            active -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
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
                                shadowElevation = if (dragging) 14.dp.toPx() else 0.dp.toPx()
                            }
                            .height(rowHeight)
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (locked) {
                                    Modifier
                                } else {
                                    Modifier.pointerInput(index, queue.size) {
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
                                    }
                                },
                            ),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .springClickable(pressedScale = 0.985f) { onPlayItem(index) }
                                .padding(start = 10.dp, end = 4.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AlbumArt(
                                    contentUri = item.artworkUri,
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                if (active) EqualizerOverlay()
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = "${item.artist} • ${item.durationMs.asTrackLength()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            var rowMenu by remember { mutableStateOf(false) }
                            Box {
                                IconButton(onClick = { rowMenu = true }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        Icons.Rounded.MoreVert,
                                        contentDescription = "Track options",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                DropdownMenu(expanded = rowMenu, onDismissRequest = { rowMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Remove from queue") },
                                        onClick = {
                                            rowMenu = false
                                            onRemove(index)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Move to top") },
                                        onClick = {
                                            rowMenu = false
                                            if (index > 0) onMove(index, 0)
                                        },
                                    )
                                }
                            }
                            Icon(
                                Icons.Rounded.DragHandle,
                                contentDescription = "Drag to reorder",
                                tint = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleAction(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .padding(start = 6.dp)
            .size(36.dp)
            .clip(CircleShape)
            .springClickable(pressedScale = 0.9f, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun SegmentPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .clip(CircleShape)
            .springClickable(pressedScale = 0.95f, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 9.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** Three animated bars overlaid on the active queue item. */
@Composable
private fun EqualizerOverlay() {
    val transition = rememberInfiniteTransition(label = "queue-eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "queue-eq-phase",
    )
    Canvas(Modifier.fillMaxWidth().height(44.dp)) {
        val barWidth = 3.dp.toPx()
        val gap = 2.dp.toPx()
        val total = barWidth * 3 + gap * 2
        val startX = (size.width - total) / 2f
        for (i in 0 until 3) {
            val amp = 0.35f + 0.65f * ((sin(phase + i * 1.7f) + 1f) / 2f)
            val h = size.height * 0.35f * amp
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.6f),
                topLeft = Offset(startX + i * (barWidth + gap), (size.height - h) / 2f),
                size = Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f),
            )
        }
    }
}
