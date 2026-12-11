package com.lumina.music.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.music.data.settings.ThemeStyle

private val LightScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    background = Color(0xFFFDF7FF),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFDF7FF),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF3EDF7),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    inverseSurface = Color(0xFF313033),
    inverseOnSurface = Color(0xFFF4EFF4),
    inversePrimary = Color(0xFFD0BCFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF121016),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF121016),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = Color(0xFF0C0A0F),
    surfaceContainerLow = Color(0xFF1A1720),
    surfaceContainer = Color(0xFF1E1B24),
    surfaceContainerHigh = Color(0xFF28242F),
    surfaceContainerHighest = Color(0xFF332F3A),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF313033),
    inversePrimary = Color(0xFF6750A4),
)

private fun amoled(base: androidx.compose.material3.ColorScheme) = base.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF08070A),
    surfaceContainer = Color(0xFF0D0C10),
    surfaceContainerHigh = Color(0xFF16151A),
    surfaceContainerHighest = Color(0xFF201E25),
    onBackground = Color(0xFFE9E4EC),
    onSurface = Color(0xFFE9E4EC),
)

/** Desaturates a palette for the two monochrome themes. */
private fun mono(base: androidx.compose.material3.ColorScheme, oled: Boolean): androidx.compose.material3.ColorScheme {
    fun grey(c: Color, min: Float = 0f): Color {
        val l = (0.299f * c.red + 0.587f * c.green + 0.114f * c.blue).coerceIn(min, 1f)
        return Color(l, l, l, c.alpha)
    }
    return base.copy(
        primary = grey(base.primary, 0.72f),
        onPrimary = grey(base.onPrimary),
        primaryContainer = grey(base.primaryContainer),
        onPrimaryContainer = grey(base.onPrimaryContainer),
        secondary = grey(base.secondary),
        secondaryContainer = grey(base.secondaryContainer),
        tertiary = grey(base.tertiary),
        tertiaryContainer = grey(base.tertiaryContainer),
        background = if (oled) Color.Black else grey(base.background),
        surface = if (oled) Color.Black else grey(base.surface),
        surfaceContainerLowest = if (oled) Color.Black else grey(base.surfaceContainerLowest),
        surfaceContainerLow = grey(base.surfaceContainerLow),
        surfaceContainer = grey(base.surfaceContainer),
        surfaceContainerHigh = grey(base.surfaceContainerHigh),
        surfaceContainerHighest = grey(base.surfaceContainerHighest),
        onSurfaceVariant = grey(base.onSurfaceVariant),
        outline = grey(base.outline),
        outlineVariant = grey(base.outlineVariant),
    )
}

private val LuminaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val LuminaTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.2).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp),
)

@Composable
fun LuminaTheme(
    themeStyle: ThemeStyle = ThemeStyle.SYSTEM,
    dynamicColor: Boolean = true,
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

    var scheme = when {
        allowDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkScheme
        else -> LightScheme
    }
    scheme = when (themeStyle) {
        ThemeStyle.AMOLED -> amoled(scheme)
        ThemeStyle.MONOCHROME -> mono(scheme, oled = false)
        ThemeStyle.MONOCHROME_OLED -> mono(scheme, oled = true)
        else -> scheme
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = LuminaTypography,
        shapes = LuminaShapes,
        content = content,
    )
}
