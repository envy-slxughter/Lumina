package com.lumina.music.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.imageLoader
import com.lumina.music.BuildConfig
import com.lumina.music.data.settings.AccentPresets
import com.lumina.music.data.settings.AppSettings
import com.lumina.music.data.settings.AppIcons
import com.lumina.music.data.settings.LyricsAlignment
import com.lumina.music.data.settings.PlayPauseShapes
import com.lumina.music.data.settings.ThemeStyle
import com.lumina.music.ui.theme.LuminaTokens
import com.lumina.music.ui.util.TonalColorCache
import com.lumina.music.ui.util.asTotalDuration
import com.lumina.music.ui.viewmodel.LibraryUiState
import java.io.File

/**
 * Settings hub. Four rounded cards (18 dp) with leading circular icon badges:
 * Appearance, Now Playing, Advanced, About. Every label uses `onSurface` /
 * `onSurfaceVariant`, so it stays legible in dark, AMOLED and monochrome themes.
 */
@Composable
fun MoreScreen(
    settings: AppSettings,
    library: LibraryUiState,
    onThemeStyle: (ThemeStyle) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onAccent: (Int?) -> Unit,
    onDynamicNowPlaying: (Boolean) -> Unit,
    onPlayPauseShape: (String) -> Unit,
    onAnimationSpeed: (Float) -> Unit,
    onLyricsAlignment: (String) -> Unit,
    onLyricsFontScale: (Float) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenIcons: () -> Unit,
    onRefreshLibrary: () -> Unit,
) {
    val context = LocalContext.current
    var showLicenses by remember { mutableStateOf(false) }
    var showDebug by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(bottom = 160.dp)) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 12.dp)) {
                Text("Settings", style = MaterialTheme.typography.displaySmall)
                Text(
                    "Sound, motion and library controls",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // ----------------------------------------------------------------- Appearance
        item {
            SettingsCard(
                title = "Appearance",
                icon = Icons.Rounded.Palette,
                accent = MaterialTheme.colorScheme.primary,
            ) {
                SegmentedRow(
                    options = listOf(
                        ThemeStyle.SYSTEM to "System",
                        ThemeStyle.DARK to "Dark",
                        ThemeStyle.LIGHT to "Light",
                    ),
                    selected = when (settings.themeStyle) {
                        ThemeStyle.LIGHT -> ThemeStyle.LIGHT
                        ThemeStyle.SYSTEM -> ThemeStyle.SYSTEM
                        else -> ThemeStyle.DARK
                    },
                    onSelect = onThemeStyle,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ToggleRow(
                    title = "Dynamic Theme",
                    subtitle = "Use the wallpaper palette on Android 12+",
                    checked = settings.dynamicColor,
                    onCheckedChange = onDynamicColor,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ToggleRow(
                    title = "Pure black theme",
                    subtitle = "AMOLED black surfaces, lifted text tones",
                    checked = settings.themeStyle == ThemeStyle.AMOLED,
                    onCheckedChange = { enabled ->
                        onThemeStyle(
                            if (enabled) {
                                ThemeStyle.AMOLED
                            } else if (settings.themeStyle == ThemeStyle.AMOLED) {
                                ThemeStyle.SYSTEM
                            } else {
                                settings.themeStyle
                            },
                        )
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                AccentPicker(
                    selected = settings.accentArgb,
                    onSelect = onAccent,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ActionRow(
                    title = "App icon",
                    subtitle = "Launcher icon style",
                    icon = Icons.Rounded.Apps,
                    onClick = onOpenIcons,
                )
            }
        }

        // ----------------------------------------------------------------- Now Playing
        item {
            SettingsCard(
                title = "Now Playing",
                icon = Icons.Rounded.PlayCircle,
                accent = MaterialTheme.colorScheme.tertiary,
            ) {
                ToggleRow(
                    title = "Use Dynamic Colors for Now Playing UI",
                    subtitle = "Tint the sheet with the album art, tone-clamped for contrast",
                    checked = settings.dynamicNowPlaying,
                    onCheckedChange = onDynamicNowPlaying,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SegmentedRow(
                    options = listOf(
                        PlayPauseShapes.SCALLOP to "Scalloped",
                        PlayPauseShapes.CIRCLE to "Circle",
                    ),
                    selected = settings.playPauseShape,
                    onSelect = onPlayPauseShape,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Animation speed",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${"%.2f".format(settings.animationSpeed)}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    androidx.compose.material3.Slider(
                        value = settings.animationSpeed,
                        onValueChange = onAnimationSpeed,
                        valueRange = 0.5f..1.6f,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Text("Customize Lyrics", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Alignment and text size in the lyrics slot",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    SegmentedRow(
                        options = listOf(
                            LyricsAlignment.START to "Left",
                            LyricsAlignment.CENTER to "Center",
                            LyricsAlignment.END to "Right",
                        ),
                        selected = settings.lyricsAlignment,
                        onSelect = onLyricsAlignment,
                        compact = true,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Font size",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(72.dp),
                        )
                        androidx.compose.material3.Slider(
                            value = settings.lyricsFontScale,
                            onValueChange = onLyricsFontScale,
                            valueRange = 0.8f..1.5f,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // ----------------------------------------------------------------- Sound
        item {
            SettingsCard(
                title = "Sound",
                icon = Icons.Rounded.Equalizer,
                accent = MaterialTheme.colorScheme.secondary,
            ) {
                ActionRow(
                    title = "Equalizer",
                    subtitle = if (settings.eqEnabled) {
                        if (settings.eqCustom) "Custom curve" else settings.eqPreset
                    } else {
                        "Off · audio processing disabled"
                    },
                    icon = Icons.Rounded.Tune,
                    onClick = onOpenEqualizer,
                )
            }
        }

        // ----------------------------------------------------------------- Advanced
        item {
            SettingsCard(
                title = "Advanced",
                icon = Icons.Rounded.CleaningServices,
                accent = MaterialTheme.colorScheme.primary,
            ) {
                ActionRow(
                    title = "Clear artwork cache",
                    subtitle = "Frees decoded album art and palette cache",
                    icon = Icons.Rounded.CleaningServices,
                    onClick = {
                        context.imageLoader.memoryCache?.clear()
                        context.imageLoader.diskCache?.clear()
                        TonalColorCache.clear()
                        Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ActionRow(
                    title = "Scan library",
                    subtitle = "${library.songs.size} songs · ${library.songs.sumOf { it.durationMs }.asTotalDuration()}",
                    icon = Icons.Rounded.Refresh,
                    onClick = onRefreshLibrary,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ActionRow(
                    title = "Export debug log",
                    subtitle = "Writes a diagnostics text file to app storage",
                    icon = Icons.Rounded.Subject,
                    onClick = {
                        val path = exportDiagnostics(context, settings, library)
                        Toast.makeText(
                            context,
                            if (path != null) "Saved to $path" else "Could not write log",
                            Toast.LENGTH_LONG,
                        ).show()
                        showDebug = path != null
                    },
                )
            }
        }

        // ----------------------------------------------------------------- About
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Lumina", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Offline music, colored by your wallpaper",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoLine("Package", BuildConfig.APPLICATION_ID)
                    InfoLine("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    InfoLine("Playback", "Media3 ExoPlayer · MediaSessionService")
                    InfoLine("Privacy", "No INTERNET permission · files stay on device")
                    Spacer(Modifier.height(10.dp))
                    TextButton(
                        onClick = { showLicenses = true },
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        Text("Open-source licenses", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) { Text("Close") }
            },
            title = { Text("Open-source licenses") },
            text = {
                Text(
                    "Lumina is built on AndroidX, Jetpack Compose, Media3, Room, Hilt, " +
                        "Coil and Palette, all licensed under Apache 2.0. Full license texts " +
                        "are bundled inside the APK under META-INF.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
    }
    if (showDebug) {
        // No-op: the toast above already reports the export path. Kept as a state hook so
        // the button can double as a "log written" indicator in a future build.
        showDebug = false
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(86.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Generic pill selector; used for theme, play-button shape and lyric alignment. */
@Composable
private fun <T> SegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    compact: Boolean = false,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = if (compact) 4.dp else 12.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            val container by animateColorAsState(
                targetValue = if (active) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = tween(200),
                label = "segment-bg",
            )
            val content by animateColorAsState(
                targetValue = if (active) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(200),
                label = "segment-fg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(container)
                    .clickable { onSelect(value) }
                    .padding(vertical = if (compact) 7.dp else 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AccentPicker(selected: Int?, onSelect: (Int?) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text("Custom Dynamic Color", style = MaterialTheme.typography.titleSmall)
        Text(
            "Accent applied on top of the current theme",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentSwatch(
                color = scheme.primary,
                selected = selected == null,
                onClick = { onSelect(null) },
            )
            AccentPresets.all.forEach { argb ->
                AccentSwatch(
                    color = Color(argb),
                    selected = selected == argb,
                    onClick = { onSelect(argb) },
                )
            }
        }
    }
}

@Composable
private fun AccentSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val ring by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
        animationSpec = tween(180),
        label = "accent-ring",
    )
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(2.dp, ring, CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Selected accent",
                tint = Color(0xFF14161A),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------------------
// App icon switching (activity-alias enable/disable)
// ---------------------------------------------------------------------------------------

private data class IconOption(
    val id: String,
    val alias: String,
    val name: String,
    val description: String,
    val accent: Color,
)

@Composable
fun AppIconScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onIconSelected: (String) -> Unit,
) {
    val context = LocalContext.current
    val current = remember(settings.appIcon) { currentIconAlias(context) }
    val options = listOf(
        IconOption(AppIcons.ids[0], "IconDefault", "Default", "Scalloped note on a soft gradient", MaterialTheme.colorScheme.primary),
        IconOption(AppIcons.ids[1], "IconAurora", "Aurora", "Glowing ring · deep violet", Color(0xFF9B7BFF)),
        IconOption(AppIcons.ids[2], "IconPrism", "Prism", "Faceted triangle on midnight blue", Color(0xFF6FA8FF)),
        IconOption(AppIcons.ids[3], "IconMono", "Mono", "Black and white hexagon", Color(0xFFCFCFCF)),
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("App icon", style = MaterialTheme.typography.titleLarge)
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(options, key = { it.id }) { option ->
                val selected = current == ".${option.alias}"
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            applyIcon(context, option.alias)
                            onIconSelected(option.id)
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(option.accent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = option.accent,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(option.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = {
                                applyIcon(context, option.alias)
                                onIconSelected(option.id)
                            },
                        )
                    }
                }
            }
            item {
                Text(
                    "Switching icons updates the launcher entry immediately. Some launchers " +
                        "cache icons until the next restart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(6.dp),
                )
            }
        }
    }
}

private fun currentIconAlias(context: Context): String {
    val pm = context.packageManager
    return listOf("IconDefault", "IconAurora", "IconPrism", "IconMono").firstOrNull { alias ->
        pm.getComponentEnabledSetting(ComponentName(context, "${context.packageName}.$alias")) ==
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }?.let { ".$it" } ?: ".IconDefault"
}

private fun applyIcon(context: Context, alias: String) {
    val pm = context.packageManager
    val packageName = context.packageName
    val aliases = listOf("IconDefault", "IconAurora", "IconPrism", "IconMono")
    pm.setComponentEnabledSetting(
        ComponentName(packageName, "$packageName.$alias"),
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        PackageManager.DONT_KILL_APP,
    )
    aliases.filter { it != alias }.forEach { other ->
        pm.setComponentEnabledSetting(
            ComponentName(packageName, "$packageName.$other"),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}

/** Writes a small diagnostics file into app-private storage (no permission needed). */
private fun exportDiagnostics(
    context: Context,
    settings: AppSettings,
    library: LibraryUiState,
): String? = runCatching {
    val dir = context.getExternalFilesDir("diagnostics") ?: context.filesDir
    dir.mkdirs()
    val file = File(dir, "lumina-diagnostics.txt")
    file.writeText(
        buildString {
            appendLine("Lumina diagnostics")
            appendLine("package=${BuildConfig.APPLICATION_ID}")
            appendLine("version=${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("sdk=${android.os.Build.VERSION.SDK_INT}")
            appendLine("device=${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
            appendLine("theme=${settings.themeStyle} dynamic=${settings.dynamicColor}")
            appendLine("amoled=${settings.themeStyle == ThemeStyle.AMOLED}")
            appendLine("npDynamic=${settings.dynamicNowPlaying} shape=${settings.playPauseShape}")
            appendLine("animationSpeed=${settings.animationSpeed}")
            appendLine("eq=${settings.eqEnabled} preset=${settings.eqPreset}")
            appendLine("songs=${library.songs.size} albums=${library.albums.size} artists=${library.artists.size}")
            appendLine("playlists=${library.playlists.size} favorites=${library.favorites.size}")
            appendLine("generated=${System.currentTimeMillis()}")
        },
    )
    file.absolutePath
}.getOrNull()
