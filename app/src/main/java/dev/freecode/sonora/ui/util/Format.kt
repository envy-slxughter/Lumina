package dev.freecode.sonora.ui.util

import java.util.Locale
import kotlin.math.max

fun Long.asTrackLength(): String {
    val totalSeconds = max(0L, this / 1000L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

fun Long.asTotalDuration(): String {
    val totalMinutes = max(0L, this / 60_000L)
    if (totalMinutes < 60) return "${totalMinutes} min"
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (minutes == 0L) "${hours} hr" else "${hours} hr ${minutes} min"
}

fun pluralize(count: Int, singular: String, plural: String = "${singular}s"): String =
    if (count == 1) "1 $singular" else "$count $plural"
