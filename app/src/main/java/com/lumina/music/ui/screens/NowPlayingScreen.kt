package com.lumina.music.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.model.Song
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.components.ScallopedPlayButton
import com.lumina.music.ui.motion.Motion
import com.lumina.music.ui.motion.rememberPressState
import com.lumina.music.ui.util.ArtworkColors
import com.lumina.music.ui.util.asTrackLength
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class NowPlayingMode { SONG, VIDEO, FLOW }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    state: PlayerUiState,
    song: Song?,
    lyrics: Lyrics,
    lyricsLoading: Boolean,
    isFavorite: Boolean,
    playCount: Int,
    palette: ArtworkColors?,
    onCollapse: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenQueue: () -> Unit,
    onSleepTimer: (Int) -> Unit,
    onSeekToLyric: (Long) -> Unit,
    onDislike: () -> Unit,
    onAddToPlaylist: () -> Unit,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onDragCollapse: (Float) -> Unit = {},
    onDragCollapseFinished: () -> Unit = {},
) {
    var mode by remember { mutableStateOf(NowPlayingMode.SONG) }
    var showLyrics by remember { mutableStateOf(false) }
    var showOutput by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val tint by animateColorAsState(
        targetValue = palette?.vibrant ?: Color(0xFF6750A4),
        animationSpec = tween(Motion.COLOR_FADE_MS),
        label = "np-tint",
    )
    val accent by animateColorAsState(
        targetValue = palette?.muted ?: Color(0xFF7D5260),
        animationSpec = tween(Motion.COLOR_FADE_MS),
        label = "np-accent",
    )
    val progress = if (state.durationMs > 0) {
        state.positionMs.toFloat() / state.durationMs
    } else {
        0f
    }
    val duration = state.durationMs

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        AlbumArt(
            contentUri = song?.contentUri ?: state.artworkUri,
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
        )
        // Palette-tinted scrim: darker at the bottom where the controls live.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.42f),
                        0.35f to tint.copy(alpha = 0.18f),
                        0.62f to Color.Black.copy(alpha = 0.62f),
                        1f to Color.Black.copy(alpha = 0.9f),
                    ),
                ),
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            // Top: close, mode pill, overflow.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close", tint = Color.White)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    ModePill(mode = mode, onModeChange = { mode = it })
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Add to playlist") },
                            leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onAddToPlaylist()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Go to album") },
                            leadingIcon = { Icon(Icons.Rounded.Album, contentDescription = null) },
                            onClick = { menuOpen = false },
                        )
                        DropdownMenuItem(
                            text = { Text("View queue") },
                            leadingIcon = { Icon(Icons.Rounded.QueueMusic, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onOpenQueue()
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            when {
                mode == NowPlayingMode.VIDEO -> VideoStage(modifier = Modifier.weight(2.2f))
                mode == NowPlayingMode.FLOW -> FlowStage(
                    tint = tint,
                    accent = accent,
                    playing = state.isPlaying,
                    modifier = Modifier.weight(2.2f),
                )
                showLyrics -> LyricsStage(
                    lyrics = lyrics,
                    loading = lyricsLoading,
                    positionMs = state.positionMs,
                    tint = tint,
                    onSeekTo = onSeekToLyric,
                    modifier = Modifier.weight(2.2f),
                )
                else -> Spacer(Modifier.weight(2.2f))
            }

            // Track info + actions.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.title.ifBlank { "Nothing playing" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.artist.ifBlank { "Unknown artist" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDislike) {
                    Icon(
                        Icons.Rounded.ThumbDown,
                        contentDescription = "Not for me",
                        tint = Color.White.copy(alpha = 0.8f),
                    )
                }
                val favPress = rememberPressState(0.82f)
                IconButton(
                    onClick = onToggleFavorite,
                    interactionSource = favPress.source,
                    modifier = Modifier.press(favPress),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Favorite",
                        tint = if (isFavorite) tint else Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            if (playCount > 0) {
                Text(
                    text = "Played $playCount times · local file",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
            Spacer(Modifier.height(14.dp))

            SeekBar(
                progress = progress,
                onSeek = onSeek,
                activeColor = Color.White,
                inactiveColor = Color.White.copy(alpha = 0.24f),
                thumbColor = Color.White,
                height = 34.dp,
            )
            Row(Modifier.fillMaxWidth()) {
                Text(
                    text = state.positionMs.asTrackLength(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = duration.asTrackLength(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.shuffle) tint else Color.White.copy(alpha = 0.6f),
                    )
                }
                SpringControl(onClick = onPrevious, size = 52.dp, description = "Previous") {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
                ScallopedPlayButton(
                    isPlaying = state.isPlaying,
                    onClick = onPlayPause,
                    size = 78.dp,
                    containerColor = Color.White,
                    contentColor = Color.Black,
                )
                SpringControl(onClick = onNext, size = 52.dp, description = "Next") {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
                IconButton(onClick = onRepeat) {
                    Icon(
                        imageVector = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_OFF) {
                            Color.White.copy(alpha = 0.6f)
                        } else {
                            tint
                        },
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                SeekBar(
                    progress = volume,
                    onSeek = onVolumeChange,
                    activeColor = Color.White.copy(alpha = 0.92f),
                    inactiveColor = Color.White.copy(alpha = 0.2f),
                    thumbColor = Color.White,
                    height = 26.dp,
                    trackHeight = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                )
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
            }

            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                UtilityPill(
                    icon = Icons.Rounded.QueueMusic,
                    onClick = onOpenQueue,
                    modifier = Modifier.weight(1f),
                )
                UtilityPill(
                    icon = Icons.Rounded.Cast,
                    label = "Phone speaker",
                    onClick = { showOutput = true },
                    modifier = Modifier.weight(1.6f),
                )
                UtilityPill(
                    icon = Icons.Rounded.Timer,
                    onClick = { showSleep = true },
                    active = state.sleepTimerEndsAt != null,
                    modifier = Modifier.weight(1f),
                )
                UtilityPill(
                    icon = Icons.Rounded.FormatQuote,
                    label = "99",
                    onClick = { showLyrics = !showLyrics },
                    active = showLyrics,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showOutput) {
        OutputDeviceSheet(
            volume = volume,
            onVolumeChange = onVolumeChange,
            onDismiss = { showOutput = false },
            tint = tint,
        )
    }
    if (showSleep) {
        SleepTimerDialog(
            initialMinutes = rememberSleepMinutes(state.sleepTimerEndsAt),
            onDismiss = { showSleep = false },
            onConfirm = { minutes ->
                onSleepTimer(minutes)
                showSleep = false
            },
        )
    }
}

// Small helper so the dialog state survives recompositions without re-deriving every frame.
@Composable
private fun rememberSleepMinutes(endsAt: Long?): Int {
    var initial by remember { mutableIntStateOf(30) }
    LaunchedEffect(endsAt) {
        if (endsAt != null) {
            val remaining = ((endsAt - System.currentTimeMillis()) / 60_000L).toInt()
            if (remaining > 0) initial = remaining
        }
    }
    return initial
}

@Composable
private fun ModePill(mode: NowPlayingMode, onModeChange: (NowPlayingMode) -> Unit) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.14f),
        contentColor = Color.White,
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
    ) {
        Row(Modifier.padding(3.dp)) {
            listOf(
                NowPlayingMode.SONG to "Song",
                NowPlayingMode.VIDEO to "Video",
                NowPlayingMode.FLOW to "Music Flow",
            ).forEach { (item, label) ->
                val selected = item == mode
                Surface(
                    shape = CircleShape,
                    color = if (selected) Color.White else Color.Transparent,
                    contentColor = if (selected) Color.Black else Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onModeChange(item) },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoStage(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.size(74.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Video mode", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Plays the video stream when the file has one. Audio-only tracks keep the artwork.",
                color = Color.White.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}

/** Simulated reactive visualiser — animated bars driven by playback state, not audio analysis. */
@Composable
private fun FlowStage(
    tint: Color,
    accent: Color,
    playing: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "flow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "flow-phase",
    )
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth(0.66f).height(140.dp)) {
            val bars = 22
            val gap = size.width / (bars * 1.7f)
            val w = gap
            for (i in 0 until bars) {
                val wave = sin(phase + i * 0.48f) * 0.5f + 0.5f
                val amp = 0.16f + 0.84f * wave
                val h = size.height * amp * (if (playing) 1f else 0.45f)
                val x = i * (w + gap)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(tint, accent)),
                    topLeft = Offset(x, (size.height - h) / 2f),
                    size = Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w / 2f),
                )
            }
        }
    }
}

@Composable
private fun LyricsStage(
    lyrics: Lyrics,
    loading: Boolean,
    positionMs: Long,
    tint: Color,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        loading -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Loading lyrics…", color = Color.White.copy(alpha = 0.6f))
        }
        lyrics.isEmpty -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                "No lyrics for this track.\nEmbed a lyrics tag or drop a matching .lrc file beside it.",
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        else -> {
            val listState = rememberLazyListState()
            val current = lyrics.indexAt(positionMs)
            LaunchedEffect(current) {
                if (current >= 0) listState.animateScrollToItem((current - 1).coerceAtLeast(0))
            }
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 60.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(lyrics.lines) { index, line ->
                    val active = index == current
                    Text(
                        text = line.text,
                        color = if (active) tint else Color.White.copy(alpha = 0.5f),
                        style = if (active) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = line.timeMs != null) { line.timeMs?.let(onSeekTo) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SpringControl(
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    description: String,
    content: @Composable () -> Unit,
) {
    val press = rememberPressState(0.82f)
    IconButton(
        onClick = onClick,
        interactionSource = press.source,
        modifier = Modifier
            .size(size)
            .press(press),
    ) {
        content()
    }
}

@Composable
private fun UtilityPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    active: Boolean = false,
) {
    Surface(
        shape = CircleShape,
        color = if (active) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.12f),
        contentColor = Color.White,
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
            if (label != null) {
                Spacer(Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun Modifier.press(press: com.lumina.music.ui.motion.PressState): Modifier =
    this.graphicsLayer {
        val s = press.scale()
        scaleX = s
        scaleY = s
    }

/**
 * Expressive seek bar: thick translucent track, solid filled portion, vertical pill thumb.
 * Tap or drag anywhere to seek; releasing commits the position.
 */
@Composable
fun SeekBar(
    progress: Float,
    onSeek: (Float) -> Unit,
    activeColor: Color,
    inactiveColor: Color,
    thumbColor: Color,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 32.dp,
    trackHeight: androidx.compose.ui.unit.Dp = 8.dp,
    onSeekFinished: (Float) -> Unit = {},
) {
    val shown by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(360, easing = LinearEasing),
        label = "seek",
    )
    var dragging by remember { mutableStateOf<Float?>(null) }
    val value = dragging ?: shown

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var fraction = (down.position.x / size.width).coerceIn(0f, 1f)
                    dragging = fraction
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        dragging = fraction
                        change.consume()
                    }
                    onSeek(fraction)
                    onSeekFinished(fraction)
                    dragging = null
                }
            },
    ) {
        val cy = size.height / 2f
        val track = trackHeight.toPx()
        val left = 3.dp.toPx()
        val right = size.width - 3.dp.toPx()
        val width = right - left
        drawRoundRect(
            color = inactiveColor,
            topLeft = Offset(left, cy - track / 2f),
            size = Size(width, track),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(track / 2f),
        )
        val activeWidth = width * value
        if (activeWidth > 0f) {
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(left, cy - track / 2f),
                size = Size(activeWidth, track),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(track / 2f),
            )
        }
        val thumbW = 5.dp.toPx()
        val thumbH = (height.toPx() * 0.55f).coerceAtLeast(track + 8.dp.toPx())
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(left + activeWidth - thumbW / 2f, cy - thumbH / 2f),
            size = Size(thumbW, thumbH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumbW / 2f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutputDeviceSheet(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    tint: Color,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Text("Playing on", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    ScallopedBadge(size = 46.dp, color = tint) {
                        Icon(Icons.Rounded.Cast, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Phone speaker", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Connected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                        )
                    }
                    Icon(Icons.Rounded.Check, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("Volume", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            SeekBar(
                progress = volume,
                onSeek = onVolumeChange,
                activeColor = MaterialTheme.colorScheme.primary,
                inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
                thumbColor = MaterialTheme.colorScheme.primary,
                height = 34.dp,
                trackHeight = 9.dp,
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Done")
            }
        }
    }
}

/** Decorative scalloped circle used for the output device and dialog badges. */
@Composable
fun ScallopedBadge(
    size: androidx.compose.ui.unit.Dp,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val bumps = 12
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outer = this.size.minDimension / 2f
            val base = outer * 0.9f
            val path = Path()
            val step = (2.0 * PI / bumps).toFloat()
            var angle = -PI.toFloat() / 2f
            path.moveTo(cx + cos(angle) * base, cy + sin(angle) * base)
            for (i in 1..bumps) {
                val next = angle + step
                val controlAngle = angle + step / 2f
                val controlX = cx + cos(controlAngle) * outer
                val controlY = cy + sin(controlAngle) * outer
                val endX = cx + cos(next) * base
                val endY = cy + sin(next) * base
                path.quadraticBezierTo(controlX, controlY, endX, endY)
                angle = next
            }
            path.close()
            drawPath(path, color)
        }
        content()
    }
}

/**
 * Centered sleep-timer dialog over a dimmed scrim, with a stepped slider, dot markers,
 * an "End of song" toggle and Reset / Cancel / OK actions.
 */
@Composable
fun SleepTimerDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val steps = listOf(0, 5, 10, 15, 20, 30, 45, 60, 90)
    var index by remember { mutableIntStateOf(steps.indexOf(initialMinutes).takeIf { it >= 0 } ?: 5) }
    var endOfSong by remember { mutableStateOf(false) }
    val minutes = steps[index]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(onClick = onDismiss)
                .padding(26.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                    ) {},
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        text = if (endOfSong) "End of song" else if (minutes == 0) "Off" else "$minutes minutes",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Sleep timer",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(20.dp))
                    SteppedSlider(
                        steps = steps.size,
                        selected = index,
                        onSelect = {
                            index = it
                            endOfSong = false
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            text = "5 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "90 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            endOfSong = true
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("End of song")
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            index = 0
                            endOfSong = false
                            onConfirm(0)
                        }) {
                            Text("Reset")
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { onConfirm(if (endOfSong) -1 else minutes) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.width(104.dp),
                        ) {
                            Text("OK")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SteppedSlider(
    steps: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val primary = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val inactiveTrack = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(steps) {
                widthPx = size.width.coerceAtLeast(1)
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val fraction = (down.position.x / widthPx).coerceIn(0f, 1f)
                    onSelect((fraction * (steps - 1)).toInt())
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val f = (change.position.x / widthPx).coerceIn(0f, 1f)
                        onSelect((f * (steps - 1)).toInt())
                        change.consume()
                    }
                }
            },
    ) {
        val cy = size.height / 2f
        val track = 8.dp.toPx()
        drawRoundRect(
            color = inactiveTrack,
            topLeft = Offset(0f, cy - track / 2f),
            size = Size(size.width, track),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(track / 2f),
        )
        val stepX = if (steps <= 1) 0f else size.width / (steps - 1)
        for (i in 0 until steps) {
            drawCircle(
                color = if (i <= selected) primary else inactive,
                radius = if (i == selected) 0f else 2.5.dp.toPx(),
                center = Offset(i * stepX, cy),
            )
        }
        val x = selected * stepX
        drawRoundRect(
            color = primary,
            topLeft = Offset(x - 4.dp.toPx(), cy - 14.dp.toPx()),
            size = Size(8.dp.toPx(), 28.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.22f),
            topLeft = Offset(0f, cy - track / 2f),
            size = Size(x, track),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(track / 2f),
        )
    }
}
