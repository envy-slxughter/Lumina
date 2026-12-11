package com.lumina.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.lumina.music.ui.util.ArtworkColors

/**
 * Drives the mini-player → full Now Playing container transform.
 *
 * [progress] is 0 when docked and 1 when fully open. It is written directly by the drag
 * handle on the mini pill and by predictive back, so the sheet tracks the finger. The
 * screen rises, scales up and un-rounds as it grows, while the scrim deepens and swallows
 * touches so the library cannot be tapped through it.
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
    palette: ArtworkColors?,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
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
    onDragCollapse: (Float) -> Unit,
    onDragCollapseFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.002f || !state.hasTrack) return

    BoxWithConstraints(modifier.fillMaxSize()) {
        val radius = lerp(28.dp, 0.dp, p)
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f * p))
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
                    alpha = ((p - 0.12f) / 0.88f).coerceIn(0f, 1f)
                    val scale = 0.94f + 0.06f * p
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - p) * 60.dp.toPx()
                }
                .clip(RoundedCornerShape(radius)),
        ) {
            NowPlayingScreen(
                state = state,
                song = song,
                lyrics = lyrics,
                lyricsLoading = lyricsLoading,
                isFavorite = isFavorite,
                playCount = playCount,
                palette = palette,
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
                onDislike = onDislike,
                onAddToPlaylist = onAddToPlaylist,
                volume = volume,
                onVolumeChange = onVolumeChange,
                onDragCollapse = onDragCollapse,
                onDragCollapseFinished = onDragCollapseFinished,
            )
        }
    }
}
