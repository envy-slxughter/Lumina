package dev.freecode.sonora.data.lyrics

import java.util.Locale

data class LyricLine(
    val timeMs: Long?,
    val text: String,
)

data class Lyrics(
    val lines: List<LyricLine>,
    val isSynced: Boolean,
    val source: String,
) {
    val isEmpty: Boolean get() = lines.isEmpty()

    /** Index of the line that should be highlighted at [positionMs]. */
    fun indexAt(positionMs: Long): Int {
        if (!isSynced) return -1
        var low = 0
        var high = lines.lastIndex
        var result = -1
        while (low <= high) {
            val mid = (low + high) / 2
            val time = lines[mid].timeMs ?: 0L
            if (time <= positionMs) {
                result = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return result
    }

    companion object {
        val Empty = Lyrics(emptyList(), false, "none")
    }
}

/**
 * Parses LRC (synced) and plain text lyrics. Multiple timestamps per line are expanded,
 * [ar:] / [ti:] style metadata is ignored, and an [offset:] tag is honoured.
 */
object LyricsParser {
    private val timeTag = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?]""")
    private val offsetTag = Regex("""\[offset:\s*([+-]?\d+)]""", RegexOption.IGNORE_CASE)

    fun parse(raw: String, source: String): Lyrics {
        if (raw.isBlank()) return Lyrics.Empty
        val normalized = raw.replace("\r\n", "\n").replace('\r', '\n')
        val offsetMs = offsetTag.find(normalized)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L

        val synced = mutableListOf<LyricLine>()
        val plain = mutableListOf<String>()

        normalized.lineSequence().forEach { line ->
            val matches = timeTag.findAll(line).toList()
            val text = timeTag.replace(line, "").trim()
            if (matches.isNotEmpty()) {
                matches.forEach { match ->
                    synced += LyricLine(
                        timeMs = toMillis(match) + offsetMs,
                        text = text.ifBlank { "♪" },
                    )
                }
            } else {
                val trimmed = line.trim()
                val isMetadata = trimmed.startsWith("[") && trimmed.contains(":")
                if (trimmed.isNotEmpty() && !isMetadata) plain += trimmed
            }
        }

        return if (synced.isNotEmpty()) {
            Lyrics(
                lines = synced.sortedBy { it.timeMs ?: 0L },
                isSynced = true,
                source = source,
            )
        } else {
            Lyrics(
                lines = plain.map { LyricLine(null, it) },
                isSynced = false,
                source = source,
            )
        }
    }

    private fun toMillis(match: MatchResult): Long {
        val minutes = match.groupValues[1].toLongOrNull() ?: 0L
        val seconds = match.groupValues[2].toLongOrNull() ?: 0L
        val fraction = when (val raw = match.groupValues[3]) {
            "" -> 0L
            else -> raw.padEnd(3, '0').take(3).toLongOrNull() ?: 0L
        }
        return (minutes * 60L + seconds) * 1000L + fraction
    }

    fun formatTimestamp(positionMs: Long): String {
        val totalSeconds = (positionMs / 1000L).coerceAtLeast(0L)
        return String.format(Locale.US, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
    }
}
