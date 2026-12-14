package com.lumina.music.ui.screens

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumina.music.data.settings.AppSettings
import com.lumina.music.data.settings.EqGroup
import com.lumina.music.data.settings.EqPresets
import com.lumina.music.ui.motion.springClickable
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onPresetSelected: (String) -> Unit,
    onKnobsSaved: (bass: Int, mid: Int, treble: Int) -> Unit,
) {
    var advanced by remember { mutableStateOf(false) }
    var bass by remember(settings.eqBass) { mutableIntStateOf(settings.eqBass) }
    var mid by remember(settings.eqMid) { mutableIntStateOf(settings.eqMid) }
    var treble by remember(settings.eqTreble) { mutableIntStateOf(settings.eqTreble) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(EchoIcons.Back, contentDescription = "Back")
            }
            Text("Equalizer", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            // Master toggle card with X / check thumb.
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Icon(EchoIcons.Equalizer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Equalizer", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Toggle professional audio processing",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconSwitch(checked = settings.eqEnabled, onCheckedChange = onEnabledChange)
                }
            }

            Spacer(Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("AutoEq Profiles", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Headphone correction curves for common targets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                ) {
                    AutoEqPill("Harman Target", active = false) {
                        onKnobsSaved(7, 3, 4)
                        bass = 7; mid = 3; treble = 4
                    }
                    AutoEqPill("Studio Flat", active = false) {
                        onKnobsSaved(2, 1, 1)
                        bass = 2; mid = 1; treble = 1
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            ModeToggle(advanced = advanced, onModeChange = { advanced = it })
            Spacer(Modifier.height(14.dp))

            if (!advanced) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                    ) {
                        Text(
                            "Shape three axes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        RadarControl(
                            bass = bass,
                            mid = mid,
                            treble = treble,
                            onChange = { b, m, t ->
                                bass = b
                                mid = m
                                treble = t
                            },
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { onKnobsSaved(bass, mid, treble) },
                            shape = CircleShape,
                            modifier = Modifier.width(150.dp),
                        ) {
                            Text("Save")
                        }
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Band gains", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        val bands = listOf("60 Hz" to bass, "230 Hz" to (bass + 1) / 2, "910 Hz" to mid, "3.6 kHz" to (mid + treble) / 2, "14 kHz" to treble)
                        bands.forEach { (label, value) ->
                            BandRow(label = label, value = value)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Advanced bands follow the three-axis shape. Save commits the curve.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onKnobsSaved(bass, mid, treble) },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Save curve")
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            EqGroup.entries.forEach { group ->
                Text(
                    text = group.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    EqPresets.of(group).forEach { preset ->
                        val active = !settings.eqCustom && settings.eqPreset == preset.name
                        Surface(
                            shape = CircleShape,
                            color = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            contentColor = if (active) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .springClickable(pressedScale = 0.94f) {
                                    onPresetSelected(preset.name)
                                },
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun IconSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val track by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(220),
        label = "switch-track",
    )
    val offset by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "switch-thumb",
    )
    Box(
        modifier = Modifier
            .width(54.dp)
            .height(32.dp)
            .clip(CircleShape)
            .background(track)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .offsetFraction(offset)
                .size(26.dp)
                .clip(CircleShape)
                .background(if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else EchoIcons.Close,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

private fun Modifier.offsetFraction(fraction: Float): Modifier =
    this.offset(x = (fraction * 22).dp)

@Composable
private fun ModeToggle(advanced: Boolean, onModeChange: (Boolean) -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(4.dp)) {
            listOf(false to "Simple", true to "Advanced").forEach { (value, label) ->
                val active = value == advanced
                Surface(
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { onModeChange(value) },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 9.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoEqPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(CircleShape)
            .springClickable(pressedScale = 0.95f, onClick = onClick),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
private fun BandRow(label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(64.dp))
        Box(
            Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(value / 10f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "+$value",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(28.dp),
        )
    }
}

/**
 * Three-axis circular radar: Mids at the top, Treble bottom-left, Bass bottom-right.
 * Dragging picks whichever axis the finger is closest to and sets that axis from the
 * projected distance, so all three nodes are reachable without overlapping hit targets.
 */
@Composable
private fun RadarControl(
    bass: Int,
    mid: Int,
    treble: Int,
    onChange: (Int, Int, Int) -> Unit,
) {
    val axes = listOf(
        Axis("Mids", -90f, mid) { v -> onChange(bass, v, treble) },
        Axis("Treble", 210f, treble) { v -> onChange(bass, mid, v) },
        Axis("Bass", 330f, bass) { v -> onChange(v, mid, treble) },
    )
    val primary = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
    BoxWithConstraints(
        Modifier
            .size(272.dp)
            .pointerInput(Unit) {
                val bounds = size
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitPointerEvent()
                        val change = down.changes.firstOrNull { it.pressed } ?: continue
                        val center = Offset(bounds.width / 2f, bounds.height / 2f)
                        val dx = change.position.x - center.x
                        val dy = change.position.y - center.y
                        val radius = minOf(bounds.width, bounds.height) / 2f - 26.dp.toPx()
                        var best = axes[0]
                        var bestDot = -Float.MAX_VALUE
                        axes.forEach { axis ->
                            val rad = Math.toRadians(axis.angle.toDouble())
                            val ax = cos(rad).toFloat()
                            val ay = sin(rad).toFloat()
                            val dot = (dx * ax + dy * ay) / radius
                            if (dot > bestDot) {
                                bestDot = dot
                                best = axis
                            }
                        }
                        best.apply((bestDot.coerceIn(0f, 1f) * 10f).toInt())
                        change.consume()
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 26.dp.toPx()
            for (ring in 1..3) {
                drawCircle(
                    color = gridColor,
                    radius = radius * ring / 3f,
                    center = center,
                    style = Stroke(1.dp.toPx()),
                )
            }
            axes.forEach { axis ->
                val rad = Math.toRadians(axis.angle.toDouble())
                val end = Offset(
                    center.x + cos(rad).toFloat() * radius,
                    center.y + sin(rad).toFloat() * radius,
                )
                drawLine(
                    color = gridColor,
                    start = center,
                    end = end,
                    strokeWidth = 1.dp.toPx(),
                )
            }
            axes.forEach { axis ->
                val rad = Math.toRadians(axis.angle.toDouble())
                val value = axis.value.coerceIn(0, 10) / 10f
                val node = Offset(
                    center.x + cos(rad).toFloat() * radius * value,
                    center.y + sin(rad).toFloat() * radius * value,
                )
                drawLine(
                    color = primary.copy(alpha = 0.55f),
                    start = center,
                    end = node,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = primary.copy(alpha = 0.25f),
                    radius = 12.dp.toPx(),
                    center = node,
                )
                drawCircle(
                    color = primary,
                    radius = 7.dp.toPx(),
                    center = node,
                )
            }
        }
        axes.forEach { axis ->
            val rad = Math.toRadians(axis.angle.toDouble())
            val radiusDp = 136.dp - 26.dp
            val value = axis.value.coerceIn(0, 10) / 10f
            val x = 136.dp + radiusDp * (cos(rad).toFloat() * value)
            val y = 136.dp + radiusDp * (sin(rad).toFloat() * value)
            Text(
                text = "+${axis.value}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = primary,
                modifier = Modifier.offsetLabel(x, y),
            )
        }
    }
}

private data class Axis(
    val label: String,
    val angle: Float,
    val value: Int,
    val apply: (Int) -> Unit,
)

private fun Modifier.offsetLabel(x: androidx.compose.ui.unit.Dp, y: androidx.compose.ui.unit.Dp): Modifier =
    this.offset(x = x - 12.dp, y = y - 8.dp)
