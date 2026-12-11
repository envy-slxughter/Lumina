package com.lumina.music.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Central motion vocabulary. Springs are intentionally under-damped (dampingRatio < 1)
 * so taps and control presses overshoot slightly, which reads as physical rather than
 * linear. Every spec is interruptible by design.
 */
object Motion {
    /** Quick, snappy overshoot for press feedback. */
    const val PRESS_DAMPING = 0.34f
    const val PRESS_STIFFNESS = 900f

    /** Playback control morphs (play <-> pause). */
    const val CONTROL_DAMPING = 0.62f
    const val CONTROL_STIFFNESS = 520f

    /** Sheet / screen settles. */
    const val SETTLE_DAMPING = 0.86f
    const val SETTLE_STIFFNESS = 380f

    /** Gentle palette + artwork crossfades. */
    const val COLOR_FADE_MS = 720
    const val ART_FADE_MS = 380

    val settle = spring<Float>(
        dampingRatio = SETTLE_DAMPING,
        stiffness = SETTLE_STIFFNESS,
    )
    val placement = spring<Float>(
        dampingRatio = 0.9f,
        stiffness = Spring.StiffnessMediumLow,
    )
    val fadeThrough = tween<Float>(durationMillis = 220)
}

/** Interaction source plus a draw-phase scale reader, so press feedback never recomposes. */
@Stable
class PressState internal constructor(
    val source: MutableInteractionSource,
    private val scaleState: State<Float>,
) {
    fun scale(): Float = scaleState.value
}

@Composable
fun rememberPressState(pressedScale: Float = 0.9f): PressState {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Motion.PRESS_DAMPING,
            stiffness = Motion.PRESS_STIFFNESS,
        ),
        label = "press-scale",
    )
    return remember(source) { PressState(source, scale) }
}

/** Clickable with a springy scale-down bounce on touch. */
fun Modifier.springClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit,
): Modifier = composed {
    val press = rememberPressState(pressedScale)
    this
        .graphicsLayer {
            val s = press.scale()
            scaleX = s
            scaleY = s
        }
        .clickable(
            interactionSource = press.source,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick,
        )
}

/**
 * Fades and lifts an item into place on first composition, staggered by [index].
 * Used for song lists so a filtered or freshly loaded library cascades in.
 */
fun Modifier.staggeredEntrance(index: Int, travel: Dp = 16.dp): Modifier = composed {
    val progress = remember { Animatable(0f) }
    val travelPx = with(LocalDensity.current) { travel.toPx() }
    LaunchedEffect(Unit) {
        if (index in 0..13) delay(index * 26L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.88f,
                stiffness = 420f,
            ),
        )
    }
    this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * travelPx
    }
}
