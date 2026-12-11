package dev.freecode.sonora.data.lyrics

import android.content.Context
import android.media.MediaMetadataRetriever
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.freecode.sonora.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads lyrics from an embedded tag or a same-name .lrc sidecar. Sidecar files are only
 * readable where scoped storage still exposes the folder, so the embedded tag is the
 * primary source and the sidecar is a convenience fallback.
 */
@Singleton
class LyricsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val cache = ConcurrentHashMap<Long, Lyrics>()

    suspend fun lyricsFor(song: Song): Lyrics = withContext(Dispatchers.IO) {
        cache[song.id]?.let { return@withContext it }
        val loaded = readEmbedded(song) ?: readSidecar(song) ?: Lyrics.Empty
        cache[song.id] = loaded
        loaded
    }

    fun invalidate(songId: Long) {
        cache.remove(songId)
    }

    private fun readSidecar(song: Song): Lyrics? {
        if (song.path.isBlank()) return null
        return runCatching {
            val sidecar = File(song.path.substringBeforeLast('.', song.path) + ".lrc")
            if (sidecar.exists() && sidecar.canRead()) {
                val text = sidecar.readText()
                if (text.isNotBlank()) LyricsParser.parse(text, "LRC file") else null
            } else {
                null
            }
        }.getOrNull()
    }

    private companion object {
        // MediaMetadataRetriever has no public constant for the USLT/TXXX lyrics frame.
        const val KEY_LYRICS = 33
    }

    private fun readEmbedded(song: Song): Lyrics? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, song.contentUri)
            val raw = retriever.extractMetadata(KEY_LYRICS)
            if (raw.isNullOrBlank()) null else LyricsParser.parse(raw, "Embedded tag")
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
