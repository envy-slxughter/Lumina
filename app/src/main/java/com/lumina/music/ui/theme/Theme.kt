package com.lumina.music.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.data.settings.ThemeStyle

/**
 * Colour tokens shared by hand-built chrome (dock, mini-player, tonal washes).
 *
 * Only Dark and Light exist. Both schemes set every "on" colour explicitly, so no label
 * can fall back to black-on-dark or white-on-white.
 */
object LuminaTokens {
    val DarkBackground = Color(0xFF0F1115)
    val DarkSurface = Color(0xFF17191F)
    val DarkSurfaceContainer = Color(0xFF1E2128)
    val DarkSurfaceContainerHigh = Color(0xFF262A32)
    val DarkSurfaceContainerHighest = Color(0xFF30343C)
    val DarkOnBackground = Color(0xFFF3F4F6)
    val DarkOnSurfaceVariant = Color(0xFF9CA3AF)

    val LightBackground = Color(0xFFF7F7FA)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceContainer = Color(0xFFF0F0F4)
    val LightOnBackground = Color(0xFF14161A)
    val LightOnSurfaceVariant = Color(0xFF5B606B)

    /** Floating dock / mini-player shell. */
    val DockSurface = Color(0xFF1A1C20)
    val DockInner = Color(0xFF2C2F36)
    val DockBorder = Color(0x14FFFFFF)
    val DockInactiveIcon = Color(0xFF9CA3AF)
    val DockSurfaceLight = Color(0xFFFFFFFF)
    val DockInnerLight = Color(0xFF1E2128)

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
    secondaryContainer = Color(0xFF2C3038),
    onSecondaryContainer = Color(0xFFE9ECF4),
    tertiary = Color(0xFFFFC9D6),
    onTertiary = Color(0xFF3D1222),
    tertiaryContainer = Color(0xFF5B2337),
    onTertiaryContainer = Color(0xFFFFE3EA),
    background = LuminaTokens.DarkBackground,
    onBackground = LuminaTokens.DarkOnBackground,
    surface = LuminaTokens.DarkSurface,
    onSurface = LuminaTokens.DarkOnBackground,
    surfaceVariant = LuminaTokens.DarkSurfaceContainerHigh,
    onSurfaceVariant = LuminaTokens.DarkOnSurfaceVariant,
    surfaceTint = Color(0xFFC7B8FF),
    surfaceBright = Color(0xFF3A3E46),
    surfaceDim = Color(0xFF0B0C0F),
    surfaceContainerLowest = Color(0xFF0B0C0F),
    surfaceContainerLow = Color(0xFF13151A),
    surfaceContainer = LuminaTokens.DarkSurfaceContainer,
    surfaceContainerHigh = LuminaTokens.DarkSurfaceContainerHigh,
    surfaceContainerHighest = LuminaTokens.DarkSurfaceContainerHighest,
    outline = Color(0xFF8B8F9A),
    outlineVariant = Color(0xFF343841),
    inverseSurface = Color(0xFFE9EAF0),
    inverseOnSurface = Color(0xFF1B1D22),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF3B0908),
    errorContainer = Color(0xFF5C1512),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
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
    background = LuminaTokens.LightBackground,
    onBackground = LuminaTokens.LightOnBackground,
    surface = LuminaTokens.LightSurface,
    onSurface = LuminaTokens.LightOnBackground,
    surfaceVariant = Color(0xFFE2E1E9),
    onSurfaceVariant = LuminaTokens.LightOnSurfaceVariant,
    surfaceTint = Color(0xFF5B4BC4),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDDDDE5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F3F8),
    surfaceContainer = LuminaTokens.LightSurfaceContainer,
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
    scrim = Color(0xFF000000),
)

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

fun schemeFor(themeStyle: ThemeStyle): ColorScheme =
    if (themeStyle == ThemeStyle.LIGHT) LightScheme else DarkScheme

fun isDarkTheme(themeStyle: ThemeStyle): Boolean = themeStyle != ThemeStyle.LIGHT

@Composable
fun LuminaTheme(
    themeStyle: ThemeStyle = ThemeStyle.DARK,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = schemeFor(themeStyle),
        typography = LuminaTypography,
        shapes = LuminaShapes,
        content = content,
    )
}
