package com.lumina.music.ui.components

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.model.Song
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.screens.NowPlayingScreen
import com.lumina.music.ui.util.AudioInfo
import com.lumina.music.ui.util.TonalColors
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.flow.StateFlow

/**
 * Container transform between the mini-player and the full Now Playing sheet.
 *
 * [progress] is 0 docked, 1 open. It is driven by a single [Animatable] in the shell, so a
 * finger drag, a tap-to-open, and Predictive Back all feed the same spring and can
 * interrupt each other without a jump.
 */
@Composable
fun NowPlayingHost(
    progress: Float,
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
    playPauseShape: String = com.lumina.music.data.settings.PlayPauseShapes.SCALLOP,
    animationSpeed: Float = 1f,
    lyricsAlignment: String = com.lumina.music.data.settings.LyricsAlignment.CENTER,
    lyricsFontScale: Float = 1f,
    onDragCollapse: (Float) -> Unit,
    onDragCollapseFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.002f || !state.hasTrack) return

    Box(modifier.fillMaxSize()) {
        // Scrim swallows touches so the library behind cannot be tapped through the sheet.
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f * p))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
        )
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = ((p - 0.1f) / 0.9f).coerceIn(0f, 1f)
                    val scale = 0.945f + 0.055f * p
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - p) * 56.dp.toPx()
                }
                .clip(RoundedCornerShape(lerp(28.dp, 0.dp, p))),
        ) {
            NowPlayingScreen(
                state = state,
                song = song,
                lyrics = lyrics,
                lyricsLoading = lyricsLoading,
                isFavorite = isFavorite,
                palette = palette,
                position = position,
                audioInfo = audioInfo,
                onCollapse = onCollapse,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                onSeek = onSeek,
                onShuffle = onShuffle,
                onRepeat = onRepeat,
                onToggleFavorite = onToggleFavorite,
                onOpenQueue = onOpenQueue,
                onSleepTimer = onSleepTimer,
                onSeekToLyric = onSeekToLyric,
                onAddToPlaylist = onAddToPlaylist,
                onSpeedChange = onSpeedChange,
                onVolumeChange = onVolumeChange,
                playPauseShape = playPauseShape,
                animationSpeed = animationSpeed,
                lyricsAlignment = lyricsAlignment,
                lyricsFontScale = lyricsFontScale,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        var total = 0f
                        detectVerticalDragGestures(
                            onDragStart = { total = 0f },
                            onDragEnd = { onDragCollapseFinished() },
                            onDragCancel = { onDragCollapseFinished() },
                            onVerticalDrag = { change, amount ->
                                change.consume()
                                total += amount
                                if (amount > 0f) onDragCollapse(amount)
                            },
                        )
                    },
            )
        }
    }
}

/** Spring used when the sheet settles open or closed. */
val SheetSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 380f)
