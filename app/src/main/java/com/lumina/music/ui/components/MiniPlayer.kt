package com.lumina.music.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.util.ArtworkColors

/**
 * Floating mini-player pill: circular artwork with a progress ring, palette-tinted
 * title, previous / scalloped play badge / next. Drags are forwarded to the host so the
 * sheet follows the finger up into the full Now Playing view.
 */
@Composable
fun MiniPlayer(
    state: PlayerUiState,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    palette: ArtworkColors? = null,
    surfaceAlpha: Float = 1f,
    onDragUp: (deltaPx: Float) -> Unit = {},
    onDragFinished: () -> Unit = {},
) {
    if (!state.hasTrack) return
    var dragTotal by remember { mutableFloatStateOf(0f) }
    val progress = if (state.durationMs > 0) {
        (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val tint = palette?.vibrant ?: MaterialTheme.colorScheme.primary
    val accent = palette?.dominant ?: MaterialTheme.colorScheme.tertiary

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 3.dp,
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = surfaceAlpha }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onDragEnd = { onDragFinished() },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        dragTotal += amount
                        onDragUp(amount)
                    },
                )
            }
            .clickable(onClick = onExpand),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
        ) {
            ArtworkRing(
                artworkUri = state.artworkUri,
                progress = progress,
                size = 48.dp,
                ringColor = tint,
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.title.ifBlank { "Nothing playing" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        brush = Brush.horizontalGradient(listOf(tint, accent)),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                )
                Text(
                    text = state.artist.ifBlank { "Unknown artist" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(22.dp),
                    )
                }
                ScallopedPlayButton(
                    isPlaying = state.isPlaying,
                    onClick = onPlayPause,
                    size = 42.dp,
                    containerColor = tint,
                    contentColor = Color.White,
                )
                IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** Height reserved for the floating mini-player plus its gap. */
val MiniPlayerHeight = 66.dp
