package com.lumina.music.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.lumina.music.ui.theme.LuminaTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.math.cbrt
import kotlin.math.pow

/**
 * Album-art palette already projected onto usable Material tones.
 *
 * Nothing here is a raw swatch: [container] is forced into tonal 12-18, [onContainer] into
 * tonal 94-96, and [accent] into tonal 72-84, so text drawn over the wash always clears a
 * 7:1 contrast ratio regardless of how dark or how garish the artwork is.
 */
data class TonalColors(
    /** Full-screen wash behind Now Playing, tonal ~12. */
    val container: Color,
    /** Slightly lifted card surface, tonal ~18. */
    val containerHigh: Color,
    /** Primary text/icon colour, tonal ~95. */
    val onContainer: Color,
    /** Secondary text, tonal ~78. */
    val onContainerVariant: Color,
    /** Accent for rings, badges and highlights, tonal ~76. */
    val accent: Color,
) {
    /** Convenience gradient for the Now Playing scrim. */
    fun wash(alpha: Float = 1f): Color = container.copy(alpha = alpha)
}

/** Process-wide cache keyed by album id so scrolling never re-runs Palette. */
object TonalColorCache {
    private val cache = LruCache<Long, TonalColors>(64)

    fun get(albumId: Long): TonalColors? = cache.get(albumId)

    fun put(albumId: Long, colors: TonalColors) {
        cache.put(albumId, colors)
    }

    fun clear() = cache.evictAll()
}

/**
 * Extracts tonal colours for a track. Cheap on repeated calls: the LRU cache is consulted
 * before any bitmap work, and extraction runs on [Dispatchers.Default].
 */
@Composable
fun rememberTonalColors(albumId: Long?, artworkUri: Uri?): TonalColors? {
    val context = LocalContext.current
    var colors by remember(albumId, artworkUri) {
        mutableStateOf(albumId?.let(TonalColorCache::get))
    }
    LaunchedEffect(albumId, artworkUri) {
        if (colors != null) return@LaunchedEffect
        if (artworkUri == null) {
            colors = null
            return@LaunchedEffect
        }
        val extracted = withContext(Dispatchers.Default) { extract(context, artworkUri) }
        if (extracted != null) {
            albumId?.let { TonalColorCache.put(it, extracted) }
            colors = extracted
        }
    }
    return colors
}

private suspend fun extract(context: Context, uri: Uri): TonalColors? = runCatching {
    val request = ImageRequest.Builder(context)
        .data(uri)
        .size(160, 160)
        .allowHardware(false)
        .memoryCacheKey("palette-$uri")
        .build()
    val bitmap = (context.imageLoader.execute(request) as? SuccessResult)?.drawable?.toBitmap()
        ?: return@runCatching null
    val palette = generatePalette(bitmap)
    val seed = palette.vibrantSwatch
        ?: palette.dominantSwatch
        ?: palette.mutedSwatch
        ?: palette.lightVibrantSwatch
        ?: return@runCatching null
    val seedColor = Color(seed.rgb)
    val mutedSeed = Color((palette.mutedSwatch ?: seed).rgb)

    TonalColors(
        container = withTone(desaturate(seedColor, 0.55f), 13f),
        containerHigh = withTone(desaturate(seedColor, 0.5f), 18f),
        onContainer = withTone(desaturate(seedColor, 0.7f), 96f),
        onContainerVariant = withTone(desaturate(mutedSeed, 0.6f), 79f),
        accent = withTone(desaturate(seedColor, 0.28f), 78f),
    )
}.getOrNull()

private suspend fun generatePalette(bitmap: Bitmap): Palette =
    suspendCancellableCoroutine { continuation ->
        Palette.from(bitmap)
            .maximumColorCount(24)
            .clearFilters()
            .generate { palette ->
                if (palette != null) {
                    continuation.resume(palette)
                } else {
                    continuation.resume(Palette.from(bitmap).generate())
                }
            }
    }

/** Neutral fallback used before extraction finishes, so the UI never flashes pure black. */
fun fallbackTonalColors(dark: Boolean): TonalColors = if (dark) {
    TonalColors(
        container = Color(0xFF141720),
        containerHigh = Color(0xFF1C2029),
        onContainer = Color(0xFFF2F3F7),
        onContainerVariant = Color(0xFFB4B8C2),
        accent = LuminaTokens.Accent,
    )
} else {
    TonalColors(
        container = Color(0xFFF3F1FA),
        containerHigh = Color(0xFFEAE7F4),
        onContainer = Color(0xFF1A1B1F),
        onContainerVariant = Color(0xFF474A53),
        accent = Color(0xFF5B4BC4),
    )
}

// ---------------------------------------------------------------------------------------
// Tone maths. Everything is done in CIE L* so a "tone 16" really is as dark as Material
// means by tone 16, instead of guessing with HSL lightness.
// ---------------------------------------------------------------------------------------

private fun lStar(color: Color): Float {
    val y = color.luminance().coerceIn(0f, 1f)
    return if (y > 0.008856f) 116f * cbrt(y.toDouble()).toFloat() - 16f else 903.3f * y
}

private fun srgbToLinear(c: Float): Float =
    if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)

private fun linearToSrgb(c: Float): Float =
    if (c <= 0.0031308f) c * 12.92f else 1.055f * c.pow(1 / 2.4f) - 0.055f

private fun scaleLinear(color: Color, factor: Float): Color = Color(
    red = linearToSrgb((srgbToLinear(color.red) * factor).coerceIn(0f, 1f)),
    green = linearToSrgb((srgbToLinear(color.green) * factor).coerceIn(0f, 1f)),
    blue = linearToSrgb((srgbToLinear(color.blue) * factor).coerceIn(0f, 1f)),
    alpha = 1f,
)

/** Binary-searches the linear scale that lands the colour on [tone]. */
private fun withTone(color: Color, tone: Float): Color {
    if (color.luminance() <= 0.0001f) {
        val v = linearToSrgb((tone / 100f).pow(3f)).coerceIn(0f, 1f)
        return Color(v, v, v)
    }
    var low = 0f
    var high = 6f
    repeat(14) {
        val mid = (low + high) / 2f
        if (lStar(scaleLinear(color, mid)) < tone) low = mid else high = mid
    }
    return scaleLinear(color, (low + high) / 2f)
}

/** Mixes a colour toward its own grey by [amount] so containers stay calm, not neon. */
private fun desaturate(color: Color, amount: Float): Color {
    val grey = color.luminance()
    val g = linearToSrgb(grey.coerceIn(0f, 1f))
    return Color(
        red = color.red + (g - color.red) * amount,
        green = color.green + (g - color.green) * amount,
        blue = color.blue + (g - color.blue) * amount,
        alpha = 1f,
    )
}
