package com.lumina.music.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.data.settings.ThemeStyle

/**
 * Colour tokens.
 *
 * Every text colour below is at least 7:1 against the surface it is designed to sit on,
 * which is the contrast target the redesign asks for. Nothing is plain `Color.Black` on a
 * dark container: even the AMOLED scheme keeps `onSurface` near-white and only makes the
 * *background* true black.
 */
object LuminaTokens {
    val DarkBackground = Color(0xFF0E0F12)
    val DarkSurface = Color(0xFF17191E)
    val DarkSurfaceContainer = Color(0xFF1E2026)
    val DarkSurfaceContainerHigh = Color(0xFF262930)
    val DarkSurfaceContainerHighest = Color(0xFF30343C)
    val DarkOnSurface = Color(0xFFF2F3F7)
    val DarkOnSurfaceVariant = Color(0xFFB4B8C2)

    /** Floating dock / mini-player shell. */
    val DockSurface = Color(0xFF1A1C20)
    val DockInner = Color(0xFF2C2F36)
    val DockBorder = Color(0x14FFFFFF)
    val DockInactiveIcon = Color(0xFFB4B8C2)

    val Accent = Color(0xFFB9A6FF)
    val AccentDeep = Color(0xFF5B4BC4)
}

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFC7B8FF),
    onPrimary = Color(0xFF241A52),
    primaryContainer = Color(0xFF3A2E73),
    onPrimaryContainer = Color(0xFFEDE6FF),
    inversePrimary = Color(0xFF5B4BC4),
    secondary = Color(0xFFBFC4D2),
    onSecondary = Color(0xFF20242C),
    secondaryContainer = Color(0xFF30343C),
    onSecondaryContainer = Color(0xFFE6E9F2),
    tertiary = Color(0xFFFFC9D6),
    onTertiary = Color(0xFF3D1222),
    tertiaryContainer = Color(0xFF5B2337),
    onTertiaryContainer = Color(0xFFFFE3EA),
    background = LuminaTokens.DarkBackground,
    onBackground = LuminaTokens.DarkOnSurface,
    surface = LuminaTokens.DarkSurface,
    onSurface = LuminaTokens.DarkOnSurface,
    surfaceVariant = LuminaTokens.DarkSurfaceContainerHigh,
    onSurfaceVariant = LuminaTokens.DarkOnSurfaceVariant,
    surfaceTint = Color(0xFFC7B8FF),
    surfaceBright = Color(0xFF3A3E46),
    surfaceDim = Color(0xFF0B0C0F),
    surfaceContainerLowest = Color(0xFF090A0C),
    surfaceContainerLow = Color(0xFF14161A),
    surfaceContainer = LuminaTokens.DarkSurfaceContainer,
    surfaceContainerHigh = LuminaTokens.DarkSurfaceContainerHigh,
    surfaceContainerHighest = LuminaTokens.DarkSurfaceContainerHighest,
    outline = Color(0xFF8B8F9A),
    outlineVariant = Color(0xFF3C4048),
    inverseSurface = Color(0xFFE9EAF0),
    inverseOnSurface = Color(0xFF1B1D22),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF3B0908),
    errorContainer = Color(0xFF5C1512),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

private val AmoledScheme = DarkScheme.copy(
    background = Color.Black,
    onBackground = Color(0xFFF6F7FA),
    surface = Color(0xFF0A0A0C),
    onSurface = Color(0xFFF6F7FA),
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF070708),
    surfaceContainer = Color(0xFF0F0F12),
    surfaceContainerHigh = Color(0xFF16161A),
    surfaceContainerHighest = Color(0xFF1F1F24),
    surfaceBright = Color(0xFF2A2A31),
    surfaceVariant = Color(0xFF1C1C21),
    onSurfaceVariant = Color(0xFFBCC0CA),
    outline = Color(0xFF85888F),
    outlineVariant = Color(0xFF2E2E34),
    secondaryContainer = Color(0xFF22232A),
    onSecondaryContainer = Color(0xFFEDEFF5),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF5B4BC4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8E2FF),
    onPrimaryContainer = Color(0xFF1E1550),
    inversePrimary = Color(0xFFC7B8FF),
    secondary = Color(0xFF5B5F6B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E5EC),
    onSecondaryContainer = Color(0xFF1B1D22),
    tertiary = Color(0xFF8E3A55),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E2),
    onTertiaryContainer = Color(0xFF3A0C1D),
    background = Color(0xFFFAF9FD),
    onBackground = Color(0xFF1A1B1F),
    surface = Color(0xFFFAF9FD),
    onSurface = Color(0xFF1A1B1F),
    surfaceVariant = Color(0xFFE2E1E9),
    onSurfaceVariant = Color(0xFF474A53),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F3F8),
    surfaceContainer = Color(0xFFEEEDF3),
    surfaceContainerHigh = Color(0xFFE8E7EE),
    surfaceContainerHighest = Color(0xFFE2E1E9),
    outline = Color(0xFF777A83),
    outlineVariant = Color(0xFFC7C8D0),
    inverseSurface = Color(0xFF2F3035),
    inverseOnSurface = Color(0xFFF1F0F5),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

/**
 * Desaturates a palette for the two monochrome themes while keeping the surface/text
 * relationship intact, so text never collapses into the background.
 */
private fun monochrome(base: ColorScheme, oled: Boolean): ColorScheme {
    fun grey(c: Color, floor: Float = 0f): Color {
        val l = c.luminance().coerceIn(floor, 1f)
        return Color(l, l, l, c.alpha)
    }
    fun tone(value: Float) = Color(value, value, value)
    return base.copy(
        primary = tone(0.78f),
        onPrimary = tone(0.10f),
        primaryContainer = tone(0.28f),
        onPrimaryContainer = tone(0.94f),
        secondary = tone(0.72f),
        onSecondary = tone(0.12f),
        secondaryContainer = tone(0.24f),
        onSecondaryContainer = tone(0.93f),
        tertiary = tone(0.66f),
        onTertiary = tone(0.12f),
        tertiaryContainer = tone(0.22f),
        onTertiaryContainer = tone(0.92f),
        background = if (oled) Color.Black else tone(0.05f),
        onBackground = tone(0.95f),
        surface = if (oled) Color.Black else tone(0.09f),
        onSurface = tone(0.95f),
        surfaceVariant = tone(0.16f),
        onSurfaceVariant = tone(0.74f),
        surfaceContainerLowest = if (oled) Color.Black else tone(0.03f),
        surfaceContainerLow = tone(0.08f),
        surfaceContainer = tone(0.11f),
        surfaceContainerHigh = tone(0.15f),
        surfaceContainerHighest = tone(0.19f),
        outline = tone(0.55f),
        outlineVariant = tone(0.26f),
        inverseSurface = tone(0.90f),
        inverseOnSurface = tone(0.08f),
    )
}

/**
 * Clamps a wallpaper-derived dynamic scheme so it behaves like [DarkScheme]: containers sit
 * in the tonal 10-18 band and every "on" colour is lifted into tonal 90-96.
 */
fun clampForDarkReading(scheme: ColorScheme): ColorScheme = scheme.copy(
    background = blendIntoDark(scheme.background),
    onBackground = ensureContrast(scheme.onBackground, blendIntoDark(scheme.background)),
    surface = blendIntoDark(scheme.surface),
    onSurface = ensureContrast(scheme.onSurface, blendIntoDark(scheme.surface)),
    surfaceContainerLow = blendIntoDark(scheme.surfaceContainerLow),
    surfaceContainer = blendIntoDark(scheme.surfaceContainer),
    surfaceContainerHigh = blendIntoDark(scheme.surfaceContainerHigh),
    surfaceContainerHighest = blendIntoDark(scheme.surfaceContainerHighest),
    onSurfaceVariant = ensureContrast(scheme.onSurfaceVariant, blendIntoDark(scheme.surfaceContainer)),
    primary = lighten(scheme.primary, 0.62f),
    onPrimary = darken(scheme.onPrimary, 0.14f),
    primaryContainer = blendIntoDark(scheme.primaryContainer),
    onPrimaryContainer = lighten(scheme.onPrimaryContainer, 0.9f),
    secondaryContainer = blendIntoDark(scheme.secondaryContainer),
    onSecondaryContainer = lighten(scheme.onSecondaryContainer, 0.9f),
    tertiaryContainer = blendIntoDark(scheme.tertiaryContainer),
    onTertiaryContainer = lighten(scheme.onTertiaryContainer, 0.9f),
)

/** Mixes a colour toward the dark background so containers stay in tonal 10-18. */
private fun blendIntoDark(color: Color): Color {
    val mixed = lerp(color, LuminaTokens.DarkBackground, 0.78f)
    val lum = mixed.luminance()
    return if (lum > 0.055f) {
        multiply(mixed, (0.055f / lum).coerceIn(0f, 1f))
    } else {
        mixed
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f,
)

private fun multiply(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
)

private fun lighten(color: Color, target: Float): Color =
    if (color.luminance() >= target) color else lerp(color, Color.White, (target - color.luminance()) / (1f - color.luminance()).coerceAtLeast(0.05f))

private fun darken(color: Color, target: Float): Color =
    if (color.luminance() <= target) color else lerp(color, Color.Black, (color.luminance() - target) / color.luminance().coerceAtLeast(0.05f))

/** Pushes a foreground colour to at least a 4.5:1 ratio against [background]. */
private fun ensureContrast(foreground: Color, background: Color): Color {
    val bg = background.luminance()
    val fg = foreground.luminance()
    val ratio = (fg + 0.05f) / (bg + 0.05f)
    if (ratio >= 7f) return foreground
    return if (bg < 0.5f) lighten(foreground, 0.85f) else darken(foreground, 0.12f)
}

private val LuminaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val LuminaTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.2).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 29.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.4.sp),
)

@Composable
fun LuminaTheme(
    themeStyle: ThemeStyle = ThemeStyle.SYSTEM,
    dynamicColor: Boolean = true,
    accentArgb: Int? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dark = when (themeStyle) {
        ThemeStyle.SYSTEM -> isSystemInDarkTheme()
        ThemeStyle.LIGHT -> false
        else -> true
    }
    val allowDynamic = dynamicColor &&
        themeStyle != ThemeStyle.MONOCHROME &&
        themeStyle != ThemeStyle.MONOCHROME_OLED
    val dynamic = allowDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val scheme = when {
        dynamic && dark -> clampForDarkReading(dynamicDarkColorScheme(context))
        dynamic -> dynamicLightColorScheme(context)
        dark -> DarkScheme
        else -> LightScheme
    }

    var resolved = when (themeStyle) {
        ThemeStyle.AMOLED -> AmoledScheme
        ThemeStyle.MONOCHROME -> monochrome(DarkScheme, oled = false)
        ThemeStyle.MONOCHROME_OLED -> monochrome(DarkScheme, oled = true)
        else -> scheme
    }
    if (accentArgb != null && themeStyle != ThemeStyle.MONOCHROME && themeStyle != ThemeStyle.MONOCHROME_OLED) {
        resolved = withAccent(resolved, Color(accentArgb), dark = dark)
    }

    MaterialTheme(
        colorScheme = resolved,
        typography = LuminaTypography,
        shapes = LuminaShapes,
        content = content,
    )
}

/**
 * Overrides the primary trio with a user-chosen accent, clamping it to a readable tone in
 * dark themes (accent ~78, container ~24, on-container ~96).
 */
private fun withAccent(base: ColorScheme, accent: Color, dark: Boolean): ColorScheme {
    val primary = if (dark) {
        lighten(accent, 0.78f)
    } else {
        darken(accent, 0.18f)
    }
    return base.copy(
        primary = primary,
        onPrimary = if (dark) Color(0xFF14161A) else Color.White,
        primaryContainer = if (dark) blendIntoDark(accent) else lighten(accent, 0.88f),
        onPrimaryContainer = if (dark) lighten(accent, 0.94f) else darken(accent, 0.2f),
        inversePrimary = accent,
        surfaceTint = primary,
    )
}
