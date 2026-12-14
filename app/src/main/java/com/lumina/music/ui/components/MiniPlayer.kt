package com.lumina.music.ui.components

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.theme.LuminaTokens
import com.lumina.music.ui.util.TonalColors
import kotlinx.coroutines.flow.StateFlow

/**
 * Floating mini-player pill, 64 dp tall, sitting 8 dp above the navigation dock.
 *
 * Position lives in a [StateFlow] and is only read by the [ProgressRing] leaf, so the pill
 * does not recompose eight times a second while a track plays.
 */
@Composable
fun MiniPlayer(
    state: PlayerUiState,
    position: StateFlow<Long>,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    palette: TonalColors? = null,
    onDragUp: (deltaPx: Float) -> Unit = {},
    onDragFinished: () -> Unit = {},
) {
    if (!state.hasTrack) return
    var dragTotal by remember { mutableFloatStateOf(0f) }

    // Tint the shell with the current album's darkest tone, but keep it inside the dock family.
    val shell = palette?.container?.let { tint ->
        Color(
            red = tint.red * 0.55f + LuminaTokens.DockSurface.red * 0.45f,
            green = tint.green * 0.55f + LuminaTokens.DockSurface.green * 0.45f,
            blue = tint.blue * 0.55f + LuminaTokens.DockSurface.blue * 0.45f,
        )
    } ?: LuminaTokens.DockSurface

    val artScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.96f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 380f),
        label = "mini-art",
    )

    Surface(
        color = shell,
        shape = CircleShape,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(1.dp, LuminaTokens.DockBorder, CircleShape)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onDragEnd = { onDragFinished() },
                    onDragCancel = { onDragFinished() },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        dragTotal += amount
                        onDragUp(amount)
                    },
                )
            }
            .clickable(onClick = onExpand),
        shadowElevation = 12.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .graphicsLayer {
                        scaleX = artScale
                        scaleY = artScale
                    },
                contentAlignment = Alignment.Center,
            ) {
                ProgressRing(
                    position = position,
                    durationMs = state.durationMs,
                    color = palette?.accent ?: Color.White,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(52.dp),
                    strokeWidth = 2.5.dp,
                )
                AlbumArt(
                    contentUri = state.artworkUri,
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = state.title.ifBlank { "Nothing playing" },
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = state.artist.ifBlank { "Unknown artist" },
                    color = LuminaTokens.DarkOnSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(
                        EchoIcons.Previous,
                        contentDescription = "Previous",
                        tint = Color.White.copy(alpha = 0.86f),
                        modifier = Modifier.size(22.dp),
                    )
                }
                PlayPauseCircle(
                    isPlaying = state.isPlaying,
                    onClick = onPlayPause,
                )
                IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                    Icon(
                        EchoIcons.Next,
                        contentDescription = "Next",
                        tint = Color.White.copy(alpha = 0.86f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** 44 dp circular play button with dark glyph, per the compact dock spec. */
@Composable
private fun PlayPauseCircle(isPlaying: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xFFF2F3F7))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) EchoIcons.Pause else EchoIcons.Play,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = Color(0xFF14161A),
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Height reserved for the floating mini-player. */
val MiniPlayerHeight = 64.dp
