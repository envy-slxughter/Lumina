package com.lumina.music.ui.util

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import com.lumina.music.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Real codec details for the "audio quality" pill, read from the actual file rather than
 * guessed from the title. Results are cached per track id.
 */
data class AudioInfo(
    val container: String,
    val bitrateKbps: Int,
    val sampleRateKhz: Float,
) {
    val label: String get() = buildString {
        append(container)
        if (bitrateKbps > 0) append(" • ").append(bitrateKbps).append(" kbps")
        if (sampleRateKhz > 0f) {
            append(" • ").append(String.format(Locale.US, "%.1f", sampleRateKhz)).append(" kHz")
        }
    }
}

object AudioInfoReader {

    private val cache = LruCache<Long, AudioInfo>(96)

    fun cached(songId: Long): AudioInfo? = cache.get(songId)

    suspend fun read(context: Context, song: Song): AudioInfo? {
        cache.get(song.id)?.let { return it }
        val info = withContext(Dispatchers.IO) { extractorInfo(context, song.contentUri) ?: retrieverInfo(context, song) }
        info?.let { cache.put(song.id, it) }
        return info
    }

    private fun extractorInfo(context: Context, uri: Uri): AudioInfo? = runCatching {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            val track = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: 0
            if (extractor.trackCount == 0) return@runCatching null
            val format = extractor.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            val bitrate = if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                format.getInteger(MediaFormat.KEY_BIT_RATE)
            } else {
                0
            }
            val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else {
                0
            }
            AudioInfo(
                container = containerLabel(mime, null),
                bitrateKbps = bitrate / 1000,
                sampleRateKhz = sampleRate / 1000f,
            )
        } finally {
            extractor.release()
        }
    }.getOrNull()

    private fun retrieverInfo(context: Context, song: Song): AudioInfo? = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, song.contentUri)
            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toIntOrNull() ?: 0
            AudioInfo(
                container = containerLabel(mime.orEmpty(), song.path),
                bitrateKbps = bitrate / 1000,
                sampleRateKhz = 0f,
            )
        } finally {
            retriever.release()
        }
    }.getOrNull()

    private fun containerLabel(mime: String, path: String?): String {
        mime.lowercase(Locale.US).let { m ->
            when {
                m.contains("mpeg") || m.contains("mp3") -> return "MP3"
                m.contains("flac") -> return "FLAC"
                m.contains("alac") -> return "ALAC"
                m.contains("opus") -> return "OPUS"
                m.contains("vorbis") || m.contains("ogg") -> return "OGG"
                m.contains("aac") || m.contains("mp4a") -> return "AAC"
                m.contains("wav") || m.contains("raw") -> return "WAV"
                m.contains("amr") -> return "AMR"
            }
        }
        val ext = path?.substringAfterLast('.', "")?.uppercase(Locale.US).orEmpty()
        return ext.ifBlank { "AUDIO" }
    }
}
