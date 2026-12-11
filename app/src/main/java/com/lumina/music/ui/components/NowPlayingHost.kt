package com.lumina.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.model.Song
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.screens.NowPlayingScreen

/**
 * Container transform between the docked mini player and the full Now Playing screen.
 *
 * The host owns one continuous [progress] value (0 = docked, 1 = expanded). Dragging the
 * mini player up writes directly into it, so the sheet tracks the finger; releasing lets
 * the caller settle with a spring. The container interpolates its bounds, corner radius and
 * surface colour, and crossfades mini content into the full screen inside it, which reads as
 * a single morphing surface rather than a slide-over.
 */
@Composable
fun NowPlayingHost(
    progress: Float,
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
    onDragCollapse: (Float) -> Unit,
    onDragCollapseFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.002f || !state.hasTrack) return

    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxSize()) {
        val containerWidth = lerp(maxWidth - 24.dp, maxWidth, p)
        val containerHeight = lerp(MiniPlayerHeight, maxHeight, p)
        val bottomOffset = lerp(-86.dp, 0.dp, p)
        val corner = lerp(24.dp, 0.dp, p)
        val containerColor = lerp(scheme.surfaceContainerHigh, scheme.surface, p)
        val miniAlpha = (1f - p / 0.4f).coerceIn(0f, 1f)
        val fullAlpha = ((p - 0.3f) / 0.55f).coerceIn(0f, 1f)

        // Scrim deepens as the sheet covers more of the library. It also swallows
        // pointer events so the library underneath cannot be tapped through the sheet.
        Box(
            Modifier
                .fillMaxSize()
                .background(scheme.scrim.copy(alpha = 0.28f * p))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = bottomOffset)
                .size(containerWidth, containerHeight)
                .clip(RoundedCornerShape(corner))
                .background(containerColor),
        ) {
            if (miniAlpha > 0.01f) {
                MiniPlayerContent(
                    state = state,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer { alpha = miniAlpha },
                )
            }
            if (fullAlpha > 0.01f) {
                NowPlayingScreen(
                    state = state,
                    song = song,
                    lyrics = lyrics,
                    lyricsLoading = lyricsLoading,
                    isFavorite = isFavorite,
                    playCount = playCount,
                    onCollapse = onCollapse,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeek = onSeek,
                    onShuffle = onShuffle,
                    onRepeat = onRepeat,
                    onToggleFavorite = onToggleFavorite,
                    onOpenQueue = onOpenQueue,
                    onOpenSleepTimer = onOpenSleepTimer,
                    onSeekToLyric = onSeekToLyric,
                    onDragCollapse = onDragCollapse,
                    onDragCollapseFinished = onDragCollapseFinished,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = fullAlpha
                            val scale = 0.96f + 0.04f * p
                            scaleX = scale
                            scaleY = scale
                        },
                )
            }
        }
    }
}
