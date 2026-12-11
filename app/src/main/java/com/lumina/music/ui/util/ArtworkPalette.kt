package com.lumina.music.ui.util

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ArtworkColors(
    val vibrant: Color,
    val dominant: Color,
    val muted: Color,
)

/**
 * Extracts a small palette from the current track's embedded artwork. The result is keyed by
 * Uri so skipping tracks automatically re-extracts while scrubbing the same track never does.
 */
@Composable
fun rememberArtworkColors(uri: Uri?): ArtworkColors? {
    val context = LocalContext.current
    var colors by remember(uri) { mutableStateOf<ArtworkColors?>(null) }
    LaunchedEffect(uri) {
        if (uri == null) {
            colors = null
            return@LaunchedEffect
        }
        colors = withContext(Dispatchers.IO) { extract(context, uri) }
    }
    return colors
}

private suspend fun extract(context: Context, uri: Uri): ArtworkColors? = runCatching {
    val request = ImageRequest.Builder(context)
        .data(uri)
        .size(192)
        .allowHardware(false)
        .build()
    val bitmap = (context.imageLoader.execute(request) as? SuccessResult)?.drawable?.toBitmap()
        ?: return@runCatching null
    val palette = Palette.from(bitmap).maximumColorCount(16).clearFilters().generate()
    val vibrant = palette.vibrantSwatch ?: palette.lightVibrantSwatch
    val dominant = palette.dominantSwatch
    val muted = palette.mutedSwatch ?: palette.darkMutedSwatch
    val fallback = dominant ?: vibrant ?: muted ?: return@runCatching null
    ArtworkColors(
        vibrant = Color(vibrant?.rgb ?: fallback.rgb),
        dominant = Color(dominant?.rgb ?: fallback.rgb),
        muted = Color(muted?.rgb ?: fallback.rgb),
    )
}.getOrNull()
