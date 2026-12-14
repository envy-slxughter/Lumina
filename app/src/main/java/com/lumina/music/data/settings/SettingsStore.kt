package com.lumina.music.data.settings

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Visual themes offered on the Theme & Colors screen. */
enum class ThemeStyle(val label: String, val description: String) {
    SYSTEM("Follow system", "Match the device day / night setting"),
    LIGHT("Light", "Bright surfaces all day"),
    DARK("Dark", "Dim, easy on the eyes"),
    AMOLED("AMOLED", "True black for OLED panels"),
    MONOCHROME("Monochrome", "Greyscale light palette"),
    MONOCHROME_OLED("Monochrome OLED", "Greyscale on true black"),
}

/** Named equalizer curves. Grouped in the UI exactly like the preset chip grids. */
enum class EqGroup(val label: String) {
    SIGNATURE("Echo Signature"),
    DOLBY("Dolby Atmos"),
    DIRAC("Dirac Audio"),
}

data class EqPreset(
    val name: String,
    val group: EqGroup,
    /** Normalised -12..+12 dB shape for low, low-mid, mid, high-mid, high bands. */
    val shape: List<Float>,
)

object EqPresets {
    val all: List<EqPreset> = listOf(
        EqPreset("Flat", EqGroup.SIGNATURE, listOf(0f, 0f, 0f, 0f, 0f)),
        EqPreset("Signature", EqGroup.SIGNATURE, listOf(5f, 3f, -1f, 2f, 4f)),
        EqPreset("Acoustic", EqGroup.SIGNATURE, listOf(1f, 3f, 2f, 3f, 1f)),
        EqPreset("Bass Boost", EqGroup.SIGNATURE, listOf(9f, 6f, 0f, -1f, 0f)),
        EqPreset("Pure Clarity", EqGroup.SIGNATURE, listOf(-2f, 0f, 2f, 4f, 3f)),
        EqPreset("Soft Bass", EqGroup.SIGNATURE, listOf(5f, 4f, 1f, 0f, -1f)),
        EqPreset("Electronic", EqGroup.SIGNATURE, listOf(7f, 2f, 1f, 3f, 5f)),
        EqPreset("Rock", EqGroup.SIGNATURE, listOf(5f, 2f, -1f, 3f, 6f)),
        EqPreset("Pop", EqGroup.SIGNATURE, listOf(2f, 4f, 2f, 3f, 2f)),
        EqPreset("Jazz", EqGroup.SIGNATURE, listOf(3f, 2f, 1f, 2f, 3f)),
        EqPreset("Voice", EqGroup.SIGNATURE, listOf(-3f, 1f, 5f, 4f, -1f)),
        EqPreset("Dolby Open", EqGroup.DOLBY, listOf(4f, 2f, 1f, 3f, 4f)),
        EqPreset("Dolby Rich", EqGroup.DOLBY, listOf(7f, 4f, 1f, 2f, 5f)),
        EqPreset("Dolby Focused", EqGroup.DOLBY, listOf(1f, 3f, 6f, 4f, 0f)),
        EqPreset("Dirac Music", EqGroup.DIRAC, listOf(3f, 1f, 2f, 4f, 3f)),
        EqPreset("Dirac Movie", EqGroup.DIRAC, listOf(6f, 2f, 4f, 5f, 2f)),
        EqPreset("Dirac Game", EqGroup.DIRAC, listOf(5f, 1f, 5f, 6f, 4f)),
    )

    fun byName(name: String): EqPreset = all.firstOrNull { it.name == name } ?: all.first()

    fun of(group: EqGroup): List<EqPreset> = all.filter { it.group == group }
}

data class AppSettings(
    val themeStyle: ThemeStyle = ThemeStyle.SYSTEM,
    val dynamicColor: Boolean = true,
    val eqEnabled: Boolean = false,
    val eqPreset: String = "Flat",
    val eqBass: Int = 0,
    val eqMid: Int = 0,
    val eqTreble: Int = 0,
    val eqCustom: Boolean = false,
    val appIcon: String = AppIcons.DEFAULT_ID,
    /* Now Playing */
    val dynamicNowPlaying: Boolean = true,
    val playPauseShape: String = PlayPauseShapes.SCALLOP,
    val animationSpeed: Float = 1f,
    val lyricsAlignment: String = LyricsAlignment.CENTER,
    val lyricsFontScale: Float = 1f,
    /* Appearance */
    val accentArgb: Int? = null,
)

object PlayPauseShapes {
    const val SCALLOP = "scallop"
    const val CIRCLE = "circle"
    val all = listOf(SCALLOP, CIRCLE)
}

object LyricsAlignment {
    const val CENTER = "center"
    const val START = "start"
    const val END = "end"
    val all = listOf(CENTER, START, END)
}

object AccentPresets {
    /** Curated accents - all pass contrast checks against the dark surfaces. */
    val all: List<Int> = listOf(
        0xFFB9A6FF.toInt(),
        0xFF9AE6C8.toInt(),
        0xFFFFB4C8.toInt(),
        0xFFA8C7FF.toInt(),
        0xFFFFD59A.toInt(),
    )
}

object AppIcons {
    const val DEFAULT_ID = "default"
    val ids = listOf("default", "aurora", "prism", "mono")
}

/**
 * Single source of truth for appearance + audio processing options. Persisted in
 * SharedPreferences so the playback service (same process) can read the same values and
 * apply equalizer changes without a round-trip through the UI.
 */
@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setDynamicColor(enabled: Boolean) = update(KEY_DYNAMIC, enabled) { copy(dynamicColor = enabled) }

    fun setThemeStyle(style: ThemeStyle) = update(KEY_THEME, style.name) { copy(themeStyle = style) }

    fun setAppIcon(id: String) = update(KEY_ICON, id) { copy(appIcon = id) }

    fun setDynamicNowPlaying(enabled: Boolean) =
        update(KEY_NP_DYNAMIC, enabled) { copy(dynamicNowPlaying = enabled) }

    fun setPlayPauseShape(shape: String) =
        update(KEY_NP_SHAPE, shape) { copy(playPauseShape = shape) }

    fun setAnimationSpeed(speed: Float) {
        val v = speed.coerceIn(0.5f, 1.6f)
        prefs.edit().putFloat(KEY_NP_ANIM, v).apply()
        _settings.value = _settings.value.copy(animationSpeed = v)
    }

    fun setLyricsAlignment(alignment: String) =
        update(KEY_LYRICS_ALIGN, alignment) { copy(lyricsAlignment = alignment) }

    fun setLyricsFontScale(scale: Float) {
        val v = scale.coerceIn(0.8f, 1.5f)
        prefs.edit().putFloat(KEY_LYRICS_SCALE, v).apply()
        _settings.value = _settings.value.copy(lyricsFontScale = v)
    }

    fun setAccentArgb(argb: Int?) {
        val editor = prefs.edit()
        if (argb == null) editor.remove(KEY_ACCENT) else editor.putInt(KEY_ACCENT, argb)
        editor.apply()
        _settings.value = _settings.value.copy(accentArgb = argb)
    }

    fun setEqEnabled(enabled: Boolean) = update(KEY_EQ_ON, enabled) { copy(eqEnabled = enabled) }

    fun setEqPreset(name: String) =
        update(KEY_EQ_PRESET, name) { copy(eqPreset = name, eqCustom = false) }

    fun setEqKnobs(bass: Int, mid: Int, treble: Int) {
        val b = bass.coerceIn(0, 10)
        val m = mid.coerceIn(0, 10)
        val t = treble.coerceIn(0, 10)
        prefs.edit()
            .putInt(KEY_EQ_BASS, b)
            .putInt(KEY_EQ_MID, m)
            .putInt(KEY_EQ_TREBLE, t)
            .putBoolean(KEY_EQ_CUSTOM, true)
            .apply()
        _settings.value = _settings.value.copy(
            eqBass = b,
            eqMid = m,
            eqTreble = t,
            eqCustom = true,
        )
    }

    private inline fun update(key: String, value: Any, changed: AppSettings.() -> AppSettings) {
        val editor = prefs.edit()
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is String -> editor.putString(key, value)
        }
        editor.apply()
        _settings.value = _settings.value.changed()
    }

    private fun read(): AppSettings = AppSettings(
        themeStyle = runCatching {
            ThemeStyle.valueOf(prefs.getString(KEY_THEME, ThemeStyle.SYSTEM.name).orEmpty())
        }.getOrDefault(ThemeStyle.SYSTEM),
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC, true),
        eqEnabled = prefs.getBoolean(KEY_EQ_ON, false),
        eqPreset = prefs.getString(KEY_EQ_PRESET, "Flat").orEmpty(),
        eqBass = prefs.getInt(KEY_EQ_BASS, 0),
        eqMid = prefs.getInt(KEY_EQ_MID, 0),
        eqTreble = prefs.getInt(KEY_EQ_TREBLE, 0),
        eqCustom = prefs.getBoolean(KEY_EQ_CUSTOM, false),
        appIcon = prefs.getString(KEY_ICON, AppIcons.DEFAULT_ID).orEmpty(),
        dynamicNowPlaying = prefs.getBoolean(KEY_NP_DYNAMIC, true),
        playPauseShape = prefs.getString(KEY_NP_SHAPE, PlayPauseShapes.SCALLOP).orEmpty(),
        animationSpeed = prefs.getFloat(KEY_NP_ANIM, 1f),
        lyricsAlignment = prefs.getString(KEY_LYRICS_ALIGN, LyricsAlignment.CENTER).orEmpty(),
        lyricsFontScale = prefs.getFloat(KEY_LYRICS_SCALE, 1f),
        accentArgb = if (prefs.contains(KEY_ACCENT)) prefs.getInt(KEY_ACCENT, 0) else null,
    )

    private companion object {
        const val PREFS_NAME = "lumina_settings"
        const val KEY_THEME = "theme_style"
        const val KEY_DYNAMIC = "dynamic_color"
        const val KEY_ICON = "app_icon"
        const val KEY_EQ_ON = "eq_enabled"
        const val KEY_EQ_PRESET = "eq_preset"
        const val KEY_EQ_BASS = "eq_bass"
        const val KEY_EQ_MID = "eq_mid"
        const val KEY_EQ_TREBLE = "eq_treble"
        const val KEY_EQ_CUSTOM = "eq_custom"
        const val KEY_NP_DYNAMIC = "np_dynamic"
        const val KEY_NP_SHAPE = "np_shape"
        const val KEY_NP_ANIM = "np_anim"
        const val KEY_LYRICS_ALIGN = "lyrics_align"
        const val KEY_LYRICS_SCALE = "lyrics_scale"
        const val KEY_ACCENT = "accent_argb"
    }
}
