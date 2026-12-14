package com.lumina.music.ui.components

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.ui.theme.LuminaTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * One destination in the floating dock. Icons are monochrome by default; only the active
 * destination gets a filled treatment plus a label.
 */
data class NavItem(
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon,
)

/**
 * Compact two-tier dock, bottom rung.
 *
 * A `CircleShape` shell (60 dp) with a 1 dp hairline border. The selected destination
 * animates open into an inner pill that shows icon + label; the rest stay as bare icons, so
 * the bar never turns into five cramped labels.
 */
@Composable
fun FloatingNavPill(
    items: List<NavItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = LuminaTokens.DockSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .height(60.dp)
            .border(1.dp, LuminaTokens.DockBorder, CircleShape),
        shadowElevation = 10.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                val container by animateColorAsState(
                    targetValue = if (active) LuminaTokens.DockInner else Color.Transparent,
                    animationSpec = tween(220),
                    label = "dock-container",
                )
                val tint by animateColorAsState(
                    targetValue = if (active) Color.White else LuminaTokens.DockInactiveIcon,
                    animationSpec = tween(220),
                    label = "dock-tint",
                )
                val scale by animateFloatAsState(
                    targetValue = if (active) 1f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 380f),
                    label = "dock-scale",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .animateContentSize(
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
                        )
                        .clip(CircleShape)
                        .background(container)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) }
                        .padding(
                            horizontal = if (active) 16.dp else 11.dp,
                            vertical = 9.dp,
                        ),
                ) {
                    Icon(
                        imageVector = if (active) item.activeIcon else item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                    )
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hero play/pause control.
 *
 * Playing = a 12-point scalloped star that breathes with a slow rotation; paused = a clean
 * circle. Both states share one animated morph float, so interrupting a press mid-morph
 * just reverses smoothly.
 */
@Composable
fun ScallopedPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    animateRotation: Boolean = true,
    spinDurationMs: Int = 18000,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 760f),
        label = "hero-press",
    )
    val morph by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
        label = "hero-morph",
    )
    val spin = rememberInfiniteTransition(label = "hero-spin")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = if (animateRotation) 360f else 0f,
        animationSpec = infiniteRepeatable(tween(spinDurationMs.coerceAtLeast(2000), easing = LinearEasing)),
        label = "hero-angle",
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val depth = morph
            val outer = this.size.minDimension / 2f - 1.dp.toPx()
            val base = outer * (1f - 0.045f * depth)
            val path = scallopPath(
                center = Offset(this.size.width / 2f, this.size.height / 2f),
                baseRadius = base,
                bumpRadius = base * (1f + 0.115f * depth),
                bumps = 12,
            )
            rotate(if (isPlaying) angle * depth else 0f) {
                drawPath(path, containerColor)
            }
        }
        Icon(
            imageVector = if (isPlaying) EchoIcons.Pause else EchoIcons.Play,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = contentColor,
            modifier = Modifier.size(size * 0.40f),
        )
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                ),
        )
    }
}

/** 12-point scalloped star path, shared by the hero button and dialog badges. */
fun scallopPath(
    center: Offset,
    baseRadius: Float,
    bumpRadius: Float,
    bumps: Int,
): Path {
    val path = Path()
    val step = (2.0 * PI / bumps).toFloat()
    fun point(radius: Float, angle: Float) = Offset(
        center.x + cos(angle) * radius,
        center.y + sin(angle) * radius,
    )
    var angle = -PI.toFloat() / 2f
    val start = point(baseRadius, angle)
    path.moveTo(start.x, start.y)
    for (i in 1..bumps) {
        val nextAngle = angle + step
        val control = point(bumpRadius, angle + step / 2f)
        val end = point(baseRadius, nextAngle)
        path.quadraticBezierTo(control.x, control.y, end.x, end.y)
        angle = nextAngle
    }
    path.close()
    return path
}

/** Small tonal badge with the scalloped silhouette, used behind sheet icons. */
@Composable
fun ScallopedBadge(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val outer = this.size.minDimension / 2f
            drawPath(
                scallopPath(
                    center = Offset(this.size.width / 2f, this.size.height / 2f),
                    baseRadius = outer * 0.88f,
                    bumpRadius = outer,
                    bumps = 12,
                ),
                color,
            )
        }
        content()
    }
}

/** Rounded-square transport button (previous / next) with a spring press. */
@Composable
fun SquareTransportButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: Color = MaterialTheme.colorScheme.onSurface,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 640f),
        label = "transport-press",
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = container,
        contentColor = content,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(size * 0.42f))
        }
    }
}
