package dev.freecode.sonora.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * A seek bar that draws the played portion as a gently animated wave. Drag or tap to seek.
 */
@Composable
fun WavySeekBar(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
    animate: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "seek-wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "phase",
    )
    var draggingFraction by remember { mutableStateOf<Float?>(null) }
    val shown = (draggingFraction ?: progress).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var fraction = (down.position.x / size.width).coerceIn(0f, 1f)
                    draggingFraction = fraction
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        draggingFraction = fraction
                        change.consume()
                    }
                    onSeek(fraction)
                    draggingFraction = null
                }
            },
    ) {
        val centerY = size.height / 2f
        val trackHeight = 4.dp.toPx()
        val waveAmplitude = 3.2.dp.toPx()
        val activeWidth = size.width * shown

        drawLine(
            color = inactiveColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = trackHeight,
            cap = StrokeCap.Round,
        )

        if (activeWidth > 0f) {
            val path = Path()
            val step = 2f
            var x = 0f
            var first = true
            while (x <= activeWidth) {
                val taper = (x / activeWidth).coerceIn(0f, 1f)
                val envelope = 0.35f + 0.65f * taper
                val y = centerY + sin(x / 26f + if (animate) phase else 0f) * waveAmplitude * envelope
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                x += step
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(width = trackHeight, cap = StrokeCap.Round),
            )
            drawCircle(
                color = activeColor,
                radius = 5.5.dp.toPx(),
                center = Offset(activeWidth, centerY),
            )
        }
    }
}
