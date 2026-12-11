package com.lumina.music.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.model.Song
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.components.EmptyState
import com.lumina.music.ui.components.WavySeekBar
import com.lumina.music.ui.motion.Motion
import com.lumina.music.ui.motion.rememberPressState
import com.lumina.music.ui.util.asTrackLength
import com.lumina.music.ui.util.rememberArtworkColors

@Composable
fun NowPlayingScreen(
    state: PlayerUiState,
    song: Song?,
    lyrics: Lyrics,
    lyricsLoading: Boolean,
    isFavorite: Boolean,
    playCount: Int,
    onCollapse: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onSeekToLyric: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onDragCollapse: (Float) -> Unit = {},
    onDragCollapseFinished: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val artworkColors = rememberArtworkColors(song?.contentUri ?: state.artworkUri)

    // Palette changes crossfade instead of snapping when the track changes.
    val tint by animateColorAsState(
        targetValue = artworkColors?.vibrant ?: scheme.primaryContainer,
        animationSpec = tween(Motion.COLOR_FADE_MS),
        label = "palette-tint",
    )
    val accent by animateColorAsState(
        targetValue = artworkColors?.muted ?: scheme.tertiaryContainer,
        animationSpec = tween(Motion.COLOR_FADE_MS),
        label = "palette-accent",
    )
    val background = Brush.verticalGradient(
        0f to lerp(tint, scheme.surface, 0.26f),
        0.42f to lerp(accent, scheme.surface, 0.84f),
        1f to scheme.surface,
    )

    var showLyrics by remember(song?.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = { onDragCollapseFinished() },
                        onVerticalDrag = { change, amount ->
                            change.consume()
                            onDragCollapse(amount)
                        },
                    )
                },
        ) {
            IconButton(onClick = onCollapse) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close now playing")
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "PLAYING FROM",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Text(
                    text = state.album.ifBlank { "Your library" },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { showLyrics = !showLyrics }) {
                Icon(
                    Icons.Rounded.Lyrics,
                    contentDescription = "Lyrics",
                    tint = if (showLyrics) scheme.primary else scheme.onSurfaceVariant,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (showLyrics) {
                LyricsPanel(
                    lyrics = lyrics,
                    loading = lyricsLoading,
                    positionMs = state.positionMs,
                    onSeekTo = onSeekToLyric,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // Album art changes slide + crossfade with a scale bounce on every track skip.
                AnimatedContent(
                    targetState = song?.id,
                    transitionSpec = {
                        (slideInHorizontally(
                            animationSpec = tween(Motion.ART_FADE_MS),
                            initialOffsetX = { it / 4 },
                        ) + fadeIn(tween(Motion.ART_FADE_MS)) + scaleIn(initialScale = 0.92f)) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(Motion.ART_FADE_MS),
                                targetOffsetX = { -it / 5 },
                            ) + fadeOut(tween(Motion.ART_FADE_MS)))
                    },
                    label = "artwork-change",
                ) { _ ->
                    AlbumArt(
                        contentUri = song?.contentUri ?: state.artworkUri,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(30.dp),
                    )
                }
            }
        }

        Column(Modifier.padding(horizontal = 26.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.title.ifBlank { "Nothing playing" },
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.artist.ifBlank { "Unknown artist" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val favoritePress = rememberPressState(0.8f)
                IconButton(
                    onClick = onToggleFavorite,
                    interactionSource = favoritePress.source,
                    modifier = Modifier.graphicsLayer {
                        val s = favoritePress.scale()
                        scaleX = s
                        scaleY = s
                    },
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Favorite",
                        tint = if (isFavorite) scheme.primary else scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (playCount > 0) {
                    "Played $playCount times on this device"
                } else {
                    "Local file · ${song?.displayAlbum.orEmpty()}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            WavySeekBar(
                progress = if (state.durationMs > 0) state.positionMs.toFloat() / state.durationMs else 0f,
                onSeek = onSeek,
                enabled = state.durationMs > 0,
                animate = state.isPlaying,
                activeColor = scheme.primary,
                accentColor = lerp(scheme.tertiary, tint, 0.55f),
                inactiveColor = scheme.onSurfaceVariant.copy(alpha = 0.22f),
            )
            Row(Modifier.fillMaxWidth()) {
                Text(
                    text = state.positionMs.asTrackLength(),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = state.durationMs.asTrackLength(),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = if (state.shuffle) "Shuffle on" else "Shuffle off",
                        tint = if (state.shuffle) scheme.primary else scheme.onSurfaceVariant,
                    )
                }
                SpringIconButton(
                    onClick = onPrevious,
                    size = 52.dp,
                    description = "Previous",
                ) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, modifier = Modifier.size(34.dp))
                }
                PlayPauseButton(isPlaying = state.isPlaying, onClick = onPlayPause)
                SpringIconButton(
                    onClick = onNext,
                    size = 52.dp,
                    description = "Next",
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(34.dp))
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
                            scheme.onSurfaceVariant
                        } else {
                            scheme.primary
                        },
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TextButton(onClick = onOpenQueue) {
                    Icon(Icons.Rounded.QueueMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Queue")
                }
                TextButton(onClick = { showLyrics = !showLyrics }) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showLyrics) "Artwork" else "Lyrics")
                }
                TextButton(onClick = onOpenSleepTimer) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (state.sleepTimerEndsAt != null) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sleep")
                }
            }
        }
    }
}

@Composable
private fun SpringIconButton(
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    description: String,
    content: @Composable () -> Unit,
) {
    val press = rememberPressState(0.84f)
    IconButton(
        onClick = onClick,
        interactionSource = press.source,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                val s = press.scale()
                scaleX = s
                scaleY = s
            },
    ) {
        content()
    }
}

@Composable
private fun PlayPauseButton(isPlaying: Boolean, onClick: () -> Unit) {
    // Corner radius morphs between squircle (play) and circle (pause) on a spring.
    val corner by animateDpAsState(
        targetValue = if (isPlaying) 26.dp else 39.dp,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = Motion.CONTROL_DAMPING,
            stiffness = Motion.CONTROL_STIFFNESS,
        ),
        label = "play-morph",
    )
    val press = rememberPressState(0.86f)
    FilledIconButton(
        onClick = onClick,
        interactionSource = press.source,
        shape = RoundedCornerShape(corner),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
            .size(78.dp)
            .graphicsLayer {
                val s = press.scale()
                scaleX = s
                scaleY = s
                shadowElevation = 10.dp.toPx()
                shape = RoundedCornerShape(corner)
                clip = true
            },
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                (fadeIn(tween(160)) + scaleIn(initialScale = 0.7f)) togetherWith fadeOut(tween(120))
            },
            label = "play-icon",
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Composable
private fun LyricsPanel(
    lyrics: Lyrics,
    loading: Boolean,
    positionMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        loading -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }

        lyrics.isEmpty -> Box(modifier, contentAlignment = Alignment.Center) {
            EmptyState(
                icon = Icons.Rounded.Lyrics,
                title = "No lyrics found",
                message = "Embed a lyrics tag or place a matching .lrc file next to the song.",
            )
        }

        lyrics.isSynced -> {
            val listState = rememberLazyListState()
            val current = lyrics.indexAt(positionMs)
            LaunchedEffect(current) {
                if (current >= 0) {
                    listState.animateScrollToItem((current - 2).coerceAtLeast(0))
                }
            }
            LazyColumn(
                state = listState,
                modifier = modifier,
                contentPadding = PaddingValues(vertical = 120.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                itemsIndexed(lyrics.lines) { index, line ->
                    val active = index == current
                    val color by animateColorAsState(
                        targetValue = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        },
                        animationSpec = tween(320),
                        label = "lyric-color",
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (active) 1.04f else 1f,
                        animationSpec = Motion.settle,
                        label = "lyric-scale",
                    )
                    Text(
                        text = line.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = color,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(CircleShape)
                            .clickable(enabled = line.timeMs != null) {
                                line.timeMs?.let(onSeekTo)
                            },
                    )
                }
            }
        }

        else -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(lyrics.lines) { _, line ->
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
