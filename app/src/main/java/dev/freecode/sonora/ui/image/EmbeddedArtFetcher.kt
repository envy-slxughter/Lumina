package dev.freecode.sonora.ui.image

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.core.graphics.drawable.toDrawable
import coil.decode.DataSource
import coil.fetch.DrawableResult
import coil.fetch.Fetcher
import coil.request.Options
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Coil fetcher that reads embedded album art straight out of an audio file, so artwork
 * still works on devices where the legacy album-art provider returns nothing.
 */
class EmbeddedArtFetcher private constructor(
    private val context: Context,
    private val data: Uri,
) : Fetcher {

    override suspend fun fetch(): DrawableResult? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, data)
            val bytes = retriever.embeddedPicture ?: return@withContext null
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return@withContext null
            DrawableResult(
                drawable = bitmap.toDrawable(context.resources),
                isSampled = false,
                dataSource = DataSource.DISK,
            )
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    class Factory(private val context: Context) : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: coil.ImageLoader): Fetcher? {
            if (data.scheme != ContentResolver.SCHEME_CONTENT) return null
            val segments = data.pathSegments
            val looksLikeAudio = segments.contains("audio") && segments.lastOrNull()?.toLongOrNull() != null
            if (!looksLikeAudio) return null
            return EmbeddedArtFetcher(context, data)
        }
    }
}
