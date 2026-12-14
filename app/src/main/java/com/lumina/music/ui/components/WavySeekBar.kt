package com.lumina.music.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.music.ui.util.asTrackLength
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.sin

/**
 * Leaf-level progress block.
 *
 * This is the *only* place playback position is collected. The player publishes the head on
 * its own flow at 8 Hz, so a tick recomposes this 90 dp strip instead of the album art,
 * the title row, or the screen behind it.
 */
@Composable
fun ProgressBlock(
    position: StateFlow<Long>,
    durationMs: Long,
    isPlaying: Boolean,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.26f),
    thumbColor: Color = MaterialTheme.colorScheme.onSurface,
    timeColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    barHeight: Dp = 40.dp,
) {
    val positionMs by position.collectAsStateWithLifecycle()
    val fraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(modifier.fillMaxWidth()) {
        WavySeekBar(
            progress = fraction,
            isPlaying = isPlaying,
            onSeek = onSeekFraction,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            thumbColor = thumbColor,
            height = barHeight,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = positionMs.asTrackLength(),
                style = MaterialTheme.typography.labelMedium,
                color = timeColor,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = durationMs.asTrackLength(),
                style = MaterialTheme.typography.labelMedium,
                color = timeColor,
            )
        }
    }
}

/**
 * Squiggly seek bar: the played portion ripples while audio is playing and settles into a
 * straight line when paused. Tap or drag anywhere to scrub.
 */
@Composable
fun WavySeekBar(
    progress: Float,
    isPlaying: Boolean,
    onSeek: (Float) -> Unit,
    activeColor: Color,
    inactiveColor: Color,
    thumbColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val target = (dragging ?: progress).coerceIn(0f, 1f)
    val shown by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(if (dragging == null) 260 else 0, easing = LinearEasing),
        label = "wave-progress",
    )
    val wave by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(420),
        label = "wave-amount",
    )
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "wave-phase",
    )

    val trackColor = inactiveColor
    val active = activeColor
    val thumb = thumbColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val width = size.width.coerceAtLeast(1)
                    var fraction = (down.position.x / width).coerceIn(0f, 1f)
                    dragging = fraction
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        fraction = (change.position.x / width).coerceIn(0f, 1f)
                        dragging = fraction
                        change.consume()
                    }
                    dragging = null
                    onSeek(fraction)
                }
            },
    ) {
        val cy = size.height / 2f
        val track = 6.dp.toPx()
        val left = 2.dp.toPx()
        val right = size.width - 2.dp.toPx()
        val usable = (right - left).coerceAtLeast(1f)
        val activeWidth = usable * shown

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(left, cy - track / 2f),
            size = Size(usable, track),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(track / 2f),
        )

        if (activeWidth > 0f) {
            val amplitude = 2.6.dp.toPx() * wave
            val path = Path()
            val segments = 56
            var x = 0f
            path.moveTo(left, cy)
            for (i in 0..segments) {
                val t = i / segments.toFloat()
                x = left + activeWidth * t
                // Taper the ripple at both ends so the wave never clips the rounded caps.
                val taper = sin(t * PI).toFloat().coerceIn(0f, 1f)
                val y = cy + sin(t * 7f * PI.toFloat() + phase) * amplitude * taper
                path.lineTo(x, y)
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(active, active)),
                style = Stroke(width = track, cap = StrokeCap.Round),
            )
        }

        if (dragging != null) {
            drawCircle(
                color = thumb.copy(alpha = 0.22f),
                radius = 13.dp.toPx(),
                center = Offset(left + activeWidth, cy),
            )
        }
        drawCircle(
            color = thumb,
            radius = if (dragging != null) 7.dp.toPx() else 6.dp.toPx(),
            center = Offset(left + activeWidth, cy),
        )
    }
}

/** Thin circular progress ring used by the mini-player artwork. */
@Composable
fun ProgressRing(
    position: StateFlow<Long>,
    durationMs: Long,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.5.dp,
) {
    val positionMs by position.collectAsStateWithLifecycle()
    val fraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(320, easing = LinearEasing),
        label = "ring",
    )
    val stroke = strokeWidth
    Canvas(modifier) {
        val inset = stroke.toPx() / 2f
        val arcSize = Size(size.width - stroke.toPx(), size.height - stroke.toPx())
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke.toPx(), cap = StrokeCap.Round),
        )
        if (animated > 0f) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

/** Compact horizontal waveform used as a decorative "now playing" indicator. */
@Composable
fun MiniWave(
    color: Color,
    playing: Boolean,
    modifier: Modifier = Modifier,
    bars: Int = 3,
) {
    val transition = rememberInfiniteTransition(label = "mini-wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "mini-wave-phase",
    )
    Canvas(modifier) {
        val barWidth = size.width / (bars * 2f - 1f)
        repeat(bars) { index ->
            val wave = (sin(phase + index * 1.9f) + 1f) / 2f
            val amp = if (playing) 0.35f + 0.65f * wave else 0.4f
            val h = size.height * amp
            drawRoundRect(
                color = color,
                topLeft = Offset(index * barWidth * 2f, (size.height - h) / 2f),
                size = Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f),
            )
        }
    }
}
