package com.lumina.music.playback

import android.media.audiofx.Equalizer
import com.lumina.music.data.settings.AppSettings
import com.lumina.music.data.settings.EqPresets
import kotlin.math.exp
import kotlin.math.ln

/**
 * Wraps Android's [Equalizer] audio effect around the ExoPlayer audio session.
 *
 * Simple mode exposes three knobs (bass / mids / treble) which are projected onto a
 * smooth Gaussian curve across the device's bands. Advanced preset chips use explicit
 * five-point shapes. Everything is applied in millibels as the platform expects.
 */
class EqualizerEngine {

    private var equalizer: Equalizer? = null
    private var sessionId: Int = 0

    fun attach(sessionId: Int, settings: AppSettings) {
        if (sessionId <= 0 || sessionId == this.sessionId) return
        release()
        this.sessionId = sessionId
        equalizer = runCatching { Equalizer(0, sessionId).apply { enabled = false } }.getOrNull()
        apply(settings)
    }

    fun apply(settings: AppSettings) {
        val eq = equalizer ?: return
        runCatching {
            eq.enabled = settings.eqEnabled
            if (!settings.eqEnabled) return@runCatching

            val bands = eq.numberOfBands.toInt().coerceAtLeast(1)
            val gains = if (settings.eqCustom) {
                customCurve(bands, settings.eqBass, settings.eqMid, settings.eqTreble)
            } else {
                presetCurve(bands, settings.eqPreset)
            }
            val range = eq.bandLevelRange
            gains.forEachIndexed { index, db ->
                val millibels = (db * 100).toInt().coerceIn(range[0].toInt(), range[1].toInt())
                eq.setBandLevel(index.toShort(), millibels.toShort())
            }
        }
    }

    fun release() {
        runCatching {
            equalizer?.enabled = false
            equalizer?.release()
        }
        equalizer = null
        sessionId = 0
    }

    /** Gaussian weighting of the three knobs (0..10) across the band spectrum. */
    private fun customCurve(bands: Int, bass: Int, mid: Int, treble: Int): List<Float> {
        val b = bass.coerceIn(0, 10) * 1.2f
        val m = mid.coerceIn(0, 10) * 1.2f
        val t = treble.coerceIn(0, 10) * 1.2f
        return List(bands) { i ->
            val x = if (bands == 1) 0.5f else i / (bands - 1f)
            fun bump(center: Float, width: Float) = exp(-((x - center) * (x - center)) / (2f * width * width))
            b * bump(0f, 0.34f) + m * bump(0.5f, 0.3f) + t * bump(1f, 0.34f)
        }
    }

    /** Samples a five-point preset shape at each device band position. */
    private fun presetCurve(bands: Int, presetName: String): List<Float> {
        val shape = EqPresets.byName(presetName).shape
        if (shape.size < 2) return List(bands) { 0f }
        val last = shape.lastIndex
        return List(bands) { i ->
            val x = if (bands == 1) 0f else i / (bands - 1f) * last
            val low = x.toInt().coerceIn(0, last - 1)
            val frac = x - low
            shape[low] * (1f - frac) + shape[low + 1] * frac
        }
    }

    private fun log2(value: Float): Float = (ln(value.toDouble()) / ln(2.0)).toFloat()
}
