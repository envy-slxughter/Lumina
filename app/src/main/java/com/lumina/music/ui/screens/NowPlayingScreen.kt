package com.lumina.music.ui.screens

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.model.Song
import com.lumina.music.playback.PlayerUiState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.components.ProgressBlock
import com.lumina.music.ui.components.ScallopedPlayButton
import com.lumina.music.ui.components.SquareTransportButton
import com.lumina.music.data.settings.LyricsAlignment
import com.lumina.music.data.settings.PlayPauseShapes
import com.lumina.music.ui.theme.LuminaTokens
import com.lumina.music.ui.util.AudioInfo
import com.lumina.music.ui.util.TonalColors
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

/**
 * XMusic-flavoured Now Playing screen.
 *
 * Everything here reads the track from [state] (which changes once per track) and the
 * playback head from [position] inside [ProgressBlock] only. There is no clock anywhere in
 * this file that would force a full-screen recomposition each tick.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    state: PlayerUiState,
    song: Song?,
    lyrics: Lyrics,
    lyricsLoading: Boolean,
    isFavorite: Boolean,
    palette: TonalColors,
    position: StateFlow<Long>,
    audioInfo: AudioInfo?,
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
    onAddToPlaylist: () -> Unit,
    onSpeedChange: (speed: Float, pitch: Float) -> Unit,
    onVolumeChange: (Float) -> Unit = {},
    playPauseShape: String = PlayPauseShapes.SCALLOP,
    animationSpeed: Float = 1f,
    lyricsAlignment: String = LyricsAlignment.CENTER,
    lyricsFontScale: Float = 1f,
    modifier: Modifier = Modifier,
) {
    var showLyrics by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var showSpeed by remember { mutableStateOf(false) }
    var showVolume by remember { mutableStateOf(false) }

    val onContainer = palette.onContainer
    val onVariant = palette.onContainerVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.container),
    ) {
        // Multi-stop wash instead of Modifier.blur: cheap on every GPU.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.container.copy(alpha = 0.92f),
                        0.38f to palette.containerHigh.copy(alpha = 0.78f),
                        0.72f to palette.container.copy(alpha = 0.94f),
                        1f to palette.container,
                    ),
                ),
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        EchoIcons.ChevronDown,
                        contentDescription = "Close now playing",
                        tint = onContainer,
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelSmall,
                        color = onVariant,
                    )
                }
                IconButton(onClick = { showVolume = true }) {
                    Icon(EchoIcons.Speaker, contentDescription = "Output device", tint = onContainer)
                }
                IconButton(onClick = onCollapse) {
                    Icon(EchoIcons.Close, contentDescription = "Minimise", tint = onContainer)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Artwork or lyrics occupy the same slot, so the layout never jumps.
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                val artSize = minOf(maxWidth, maxHeight * 0.96f)
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(artSize),
                ) {
                    Crossfade(
                        targetState = showLyrics,
                        animationSpec = tween(260),
                        label = "lyrics-swap",
                    ) { showingLyrics ->
                        if (showingLyrics) {
                            LyricsPanel(
                                lyrics = lyrics,
                                loading = lyricsLoading,
                                position = position,
                                onSeekTo = onSeekToLyric,
                                onContainer = onContainer,
                                onVariant = onVariant,
                                accent = palette.accent,
                                alignment = lyricsAlignment,
                                fontScale = lyricsFontScale,
                            )
                        } else {
                            AnimatedContent(
                                targetState = state.currentSongId,
                                transitionSpec = {
                                    (
                                        slideInHorizontally(tween(320)) { it / 3 } +
                                            fadeIn(tween(260)) +
                                            scaleIn(tween(320), initialScale = 0.92f)
                                        ) togetherWith (
                                        slideOutHorizontally(tween(260)) { -it / 4 } +
                                            fadeOut(tween(200)) +
                                            scaleOut(tween(260), targetScale = 1.04f)
                                        )
                                },
                                label = "art-swap",
                            ) { targetId ->
                                AlbumArt(
                                    contentUri = if (targetId == state.currentSongId) {
                                        song?.contentUri ?: state.artworkUri
                                    } else {
                                        state.artworkUri
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(24.dp)),
                                    shape = RoundedCornerShape(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Title, artist, flanking circular actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CircularAction(
                    icon = if (isFavorite) EchoIcons.HeartFilled else EchoIcons.Heart,
                    description = if (isFavorite) "Remove favourite" else "Add to favourites",
                    active = isFavorite,
                    container = palette.accent,
                    onContainer = palette.onContainer,
                    onClick = onToggleFavorite,
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                ) {
                    Text(
                        text = state.title.ifBlank { "Nothing playing" },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = onContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = state.artist.ifBlank { "Unknown artist" },
                        fontSize = 15.sp,
                        color = onVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                CircularAction(
                    icon = EchoIcons.PlaylistAdd,
                    description = "Add to playlist",
                    active = false,
                    container = palette.accent,
                    onContainer = palette.onContainer,
                    onClick = onAddToPlaylist,
                )
            }

            Spacer(Modifier.height(10.dp))
            ProgressBlock(
                position = position,
                durationMs = state.durationMs,
                isPlaying = state.isPlaying,
                onSeekFraction = onSeek,
                activeColor = palette.accent,
                inactiveColor = onContainer.copy(alpha = 0.2f),
                thumbColor = onContainer,
                timeColor = onVariant,
                barHeight = 38.dp,
            )

            Spacer(Modifier.height(14.dp))

            // Hero transport
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SquareTransportButton(
                    icon = EchoIcons.Previous,
                    description = "Previous",
                    onClick = onPrevious,
                    container = onContainer.copy(alpha = 0.12f),
                    content = onContainer,
                )
                Spacer(Modifier.width(26.dp))
                if (playPauseShape == PlayPauseShapes.CIRCLE) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(onContainer)
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) {
                                EchoIcons.Pause
                            } else {
                                EchoIcons.Play
                            },
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = palette.container,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                } else {
                    ScallopedPlayButton(
                        isPlaying = state.isPlaying,
                        onClick = onPlayPause,
                        size = 76.dp,
                        containerColor = onContainer,
                        contentColor = palette.container,
                        spinDurationMs = (18000 / animationSpeed.coerceAtLeast(0.5f)).toInt(),
                    )
                }
                Spacer(Modifier.width(26.dp))
                SquareTransportButton(
                    icon = EchoIcons.Next,
                    description = "Next",
                    onClick = onNext,
                    container = onContainer.copy(alpha = 0.12f),
                    content = onContainer,
                )
            }

            // Audio quality pill
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = CircleShape,
                color = onContainer.copy(alpha = 0.08f),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(
                        EchoIcons.Speed,
                        contentDescription = null,
                        tint = onVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = audioInfo?.label ?: "Reading stream…",
                        style = MaterialTheme.typography.labelMedium,
                        color = onVariant,
                    )
                    if (state.speed != 1f) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "· ${"%.2f".format(state.speed)}×",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // 6-icon utility bar
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = onContainer.copy(alpha = 0.08f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, onContainer.copy(alpha = 0.07f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                ) {
                    UtilityIcon(
                        icon = EchoIcons.Lyrics,
                        label = "Lyrics",
                        active = showLyrics,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                    ) { showLyrics = !showLyrics }
                    UtilityIcon(
                        icon = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) {
                            EchoIcons.RepeatOne
                        } else {
                            EchoIcons.Repeat
                        },
                        label = "Repeat",
                        active = state.repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                        onClick = onRepeat,
                    )
                    UtilityIcon(
                        icon = EchoIcons.Shuffle,
                        label = "Shuffle",
                        active = state.shuffle,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                        onClick = onShuffle,
                    )
                    UtilityIcon(
                        icon = EchoIcons.Queue,
                        label = "Queue",
                        active = false,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenQueue,
                    )
                    UtilityIcon(
                        icon = EchoIcons.SleepTimer,
                        label = "Sleep timer",
                        active = state.sleepTimerEndsAt != null,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                    ) { showSleep = true }
                    UtilityIcon(
                        icon = EchoIcons.Speed,
                        label = "Playback speed",
                        active = state.speed != 1f,
                        tint = onContainer,
                        activeContainer = palette.accent,
                        modifier = Modifier.weight(1f),
                    ) { showSpeed = true }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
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
    if (showVolume) {
        OutputVolumeSheet(
            volume = state.volume,
            onVolumeChange = onVolumeChange,
            onDismiss = { showVolume = false },
        )
    }
    if (showSpeed) {
        PlaybackSpeedSheet(
            initialSpeed = state.speed,
            initialPitch = state.pitch,
            onDismiss = { showSpeed = false },
            onApply = { speed, pitch ->
                onSpeedChange(speed, pitch)
                showSpeed = false
            },
        )
    }
}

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
private fun CircularAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    container: Color,
    onContainer: Color,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (active) container else onContainer.copy(alpha = 0.1f),
        animationSpec = tween(220),
        label = "circular-action-bg",
    )
    val tint by animateColorAsState(
        targetValue = if (active) Color(0xFF14161A) else onContainer,
        animationSpec = tween(220),
        label = "circular-action-tint",
    )
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun UtilityIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    tint: Color,
    activeContainer: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (active) activeContainer.copy(alpha = 0.9f) else Color.Transparent,
        animationSpec = tween(200),
        label = "utility-bg",
    )
    val fg by animateColorAsState(
        targetValue = if (active) Color(0xFF14161A) else tint.copy(alpha = 0.88f),
        animationSpec = tween(200),
        label = "utility-fg",
    )
    Box(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .height(42.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(20.dp))
    }
}

/**
 * Lyrics slot. Reads the playback head itself, so the auto-scroll does not force the rest
 * of Now Playing to recompose.
 */
@Composable
private fun LyricsPanel(
    lyrics: Lyrics,
    loading: Boolean,
    position: StateFlow<Long>,
    onSeekTo: (Long) -> Unit,
    onContainer: Color,
    onVariant: Color,
    accent: Color,
    alignment: String,
    fontScale: Float,
) {
    val textAlign = when (alignment) {
        LyricsAlignment.START -> TextAlign.Start
        LyricsAlignment.END -> TextAlign.End
        else -> TextAlign.Center
    }
    val baseSize = 15.sp * fontScale
    val positionMs by position.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val current = if (lyrics.isEmpty) -1 else lyrics.indexAt(positionMs)
    LaunchedEffect(current) {
        if (current > 0) listState.animateScrollToItem((current - 1).coerceAtLeast(0))
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = onContainer.copy(alpha = 0.06f),
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            loading -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Loading lyrics…", color = onVariant)
            }
            lyrics.isEmpty -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        EchoIcons.Lyrics,
                        contentDescription = null,
                        tint = onVariant,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Hmm, No lyrics found ¯\\_(ツ)_/¯",
                        color = onVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 56.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(
                    items = lyrics.lines,
                    key = { index, _ -> "line-$index" },
                    contentType = { _, _ -> "lyric" },
                ) { index, line ->
                    val active = index == current
                    Text(
                        text = line.text,
                        color = if (active) accent else onVariant,
                        fontSize = baseSize,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = textAlign,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = line.timeMs != null) { line.timeMs?.let(onSeekTo) },
                    )
                }
            }
        }
    }
}

/**
 * Playback Speed & Tempo sheet, wired to ExoPlayer's `PlaybackParameters`. Speed changes
 * both rate and pitch; Tempo scales the pitch multiplier independently.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackSpeedSheet(
    initialSpeed: Float,
    initialPitch: Float,
    onDismiss: () -> Unit,
    onApply: (speed: Float, pitch: Float) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var speed by remember { mutableFloatStateOf(initialSpeed.coerceIn(0.25f, 4f)) }
    var pitch by remember { mutableFloatStateOf(initialPitch.coerceIn(0.25f, 4f)) }
    var locked by remember { mutableStateOf(false) }
    val presets = listOf(0.5f, 0.75f, 1.0f, 1.25f)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Playback Speed & Tempo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Applies to the active player session only.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))

            SliderRow(
                label = "Speed",
                value = speed,
                enabled = !locked,
                onValueChange = { speed = it },
            )
            Spacer(Modifier.height(8.dp))
            SliderRow(
                label = "Tempo",
                value = pitch,
                enabled = !locked,
                onValueChange = { pitch = it },
            )

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    val active = kotlin.math.abs(speed - preset) < 0.01f
                    Surface(
                        shape = CircleShape,
                        color = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (active) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !locked) { speed = preset },
                    ) {
                        Text(
                            text = "${"%.2f".format(preset).trimEnd('0').trimEnd('.')}x",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Lock Speed & Tempo", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Keep these values when the track changes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = locked, onCheckedChange = { locked = it })
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        onApply(
                            speed,
                            if (locked) initialPitch else pitch,
                        )
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.width(130.dp),
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${"%.2f".format(value)}x",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.25f..4f,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
        )
    }
}

/**
 * Sleep timer dialog: stepped slider, "End of song" pill, Reset / Cancel / OK.
 * Uses only theme colours so it is readable in light, dark and AMOLED.
 */
@Composable
fun SleepTimerDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val steps = listOf(0, 5, 10, 15, 20, 30, 45, 60, 90)
    var index by remember {
        mutableIntStateOf(steps.indexOf(initialMinutes).takeIf { it >= 0 } ?: 5)
    }
    var endOfSong by remember { mutableStateOf(false) }
    val minutes = steps[index]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(onClick = onDismiss)
                .padding(26.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource(),
                        indication = null,
                    ) {},
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        text = when {
                            endOfSong -> "End of song"
                            minutes == 0 -> "Off"
                            else -> "$minutes minutes"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "Sleep timer",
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
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            "5 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "90 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { endOfSong = true },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Icon(EchoIcons.SleepTimer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("End of song")
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            index = 0
                            endOfSong = false
                            onConfirm(0)
                        }) { Text("Reset", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { onConfirm(if (endOfSong) -1 else minutes) },
                            shape = CircleShape,
                            modifier = Modifier.width(104.dp),
                        ) { Text("OK") }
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
    val track = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)

    androidx.compose.foundation.Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(steps) {
                widthPx = size.width.coerceAtLeast(1)
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val width = size.width.coerceAtLeast(1)
                    onSelect(((down.position.x / width).coerceIn(0f, 1f) * (steps - 1)).roundToInt())
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        onSelect(((change.position.x / width).coerceIn(0f, 1f) * (steps - 1)).roundToInt())
                        change.consume()
                    }
                }
            },
    ) {
        val cy = size.height / 2f
        val bar = 8.dp.toPx()
        drawRoundRect(
            color = track,
            topLeft = Offset(0f, cy - bar / 2f),
            size = androidx.compose.ui.geometry.Size(size.width, bar),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(bar / 2f),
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
            color = primary.copy(alpha = 0.2f),
            topLeft = Offset(0f, cy - bar / 2f),
            size = androidx.compose.ui.geometry.Size(x, bar),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(bar / 2f),
        )
        drawRoundRect(
            color = primary,
            topLeft = Offset(x - 4.dp.toPx(), cy - 14.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 28.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
        )
    }
}

/**
 * Output Device sheet: device label plus a volume slider bound to the active player.
 * Slide-up sheet, same shape language as the speed and sleep sheets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutputVolumeSheet(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var value by remember { mutableFloatStateOf(volume.coerceIn(0f, 1f)) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Text("Output Device", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Volume applies to this device",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Icon(
                        EchoIcons.Speaker,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(22.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("This device", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (value <= 0.001f) "Muted" else "${(value * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "${(value * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = value,
                onValueChange = {
                    value = it
                    onVolumeChange(it)
                },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Done") }
        }
    }
}
