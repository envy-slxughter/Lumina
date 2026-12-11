package com.lumina.music.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumina.music.BuildConfig
import com.lumina.music.data.settings.AppSettings
import com.lumina.music.data.settings.AppIcons
import com.lumina.music.data.settings.ThemeStyle
import com.lumina.music.ui.motion.springClickable
import com.lumina.music.ui.util.asTotalDuration
import com.lumina.music.ui.viewmodel.LibraryUiState

@Composable
fun MoreScreen(
    settings: AppSettings,
    library: LibraryUiState,
    onOpenEqualizer: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenIcons: () -> Unit,
    onRefreshLibrary: () -> Unit,
) {
    LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 140.dp),
    ) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 10.dp)) {
                Text("More", style = MaterialTheme.typography.displaySmall)
                Text(
                    "Make Lumina yours",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer,
                                ),
                            ),
                        ),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(
                            "Lumina",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "Offline music, colored by your wallpaper",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }
        item { SectionLabel("Sound") }
        item {
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Equalizer,
                    title = "Equalizer",
                    subtitle = if (settings.eqEnabled) {
                        if (settings.eqCustom) "Custom curve" else settings.eqPreset
                    } else {
                        "Off · audio processing disabled"
                    },
                    onClick = onOpenEqualizer,
                )
            }
        }
        item { SectionLabel("Appearance") }
        item {
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = "Theme & Colors",
                    subtitle = settings.themeStyle.label,
                    onClick = onOpenTheme,
                )
                HorizontalDivider(Modifier.padding(horizontal = 18.dp))
                SettingsRow(
                    icon = Icons.Rounded.Apps,
                    title = "App icon",
                    subtitle = "Launcher icon style",
                    onClick = onOpenIcons,
                )
            }
        }
        item { SectionLabel("Library") }
        item {
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Refresh,
                    title = "Rescan device audio",
                    subtitle = "${library.songs.size} songs · ${library.songs.sumOf { it.durationMs }.asTotalDuration()}",
                    onClick = onRefreshLibrary,
                )
            }
        }
        item { SectionLabel("About") }
        item {
            SettingsCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Lumina ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Local, offline playback with Media3. Files never leave the device and " +
                            "the app declares no INTERNET permission.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "MP3 · FLAC · WAV · OGG · M4A",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 26.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .springClickable(pressedScale = 0.99f, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class ThemeCard(
    val style: ThemeStyle,
    val icon: ImageVector,
    val colors: List<Color>,
)

@Composable
fun ThemeScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onThemeStyle: (ThemeStyle) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val cards = remember(scheme) {
        listOf(
            ThemeCard(ThemeStyle.SYSTEM, Icons.Rounded.SettingsBrightness, listOf(scheme.primary, scheme.tertiary)),
            ThemeCard(ThemeStyle.LIGHT, Icons.Rounded.LightMode, listOf(Color(0xFFFFFBFE), Color(0xFFEADDFF))),
            ThemeCard(ThemeStyle.DARK, Icons.Rounded.DarkMode, listOf(Color(0xFF1C1B1F), Color(0xFF4F378B))),
            ThemeCard(ThemeStyle.AMOLED, Icons.Rounded.Contrast, listOf(Color.Black, Color(0xFF2A1B4D))),
            ThemeCard(ThemeStyle.MONOCHROME, Icons.Rounded.WbSunny, listOf(Color(0xFFF2F0F4), Color(0xFFB9B6BE))),
            ThemeCard(ThemeStyle.MONOCHROME_OLED, Icons.Rounded.Contrast, listOf(Color.Black, Color(0xFF3A3A3A))),
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "Theme & Colors", onBack = onBack)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cards) { card ->
                val selected = settings.themeStyle == card.style
                val border by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(200),
                    label = "theme-border",
                )
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, border, RoundedCornerShape(24.dp))
                        .springClickable(pressedScale = 0.97f) { onThemeStyle(card.style) },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.35f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(card.colors)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                card.icon,
                                contentDescription = null,
                                tint = card.colors.last(),
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                card.style.label,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            card.style.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
            }
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Spacer(Modifier.height(4.dp))
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp),
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Dynamic color", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Material You wallpaper palette on Android 12+",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = settings.dynamicColor, onCheckedChange = onDynamicColor)
                    }
                }
            }
        }
    }
}

private data class IconOption(
    val id: String,
    val alias: String,
    val name: String,
    val description: String,
    val accent: Color,
    val shape: Int,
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
        IconOption(
            AppIcons.ids[0], "IconDefault", "Default",
            "Lumina's original scalloped note on a soft gradient",
            MaterialTheme.colorScheme.primary, 0,
        ),
        IconOption(
            AppIcons.ids[1], "IconAurora", "Aurora",
            "Glowing ring with a note inside — deep violet",
            Color(0xFF9B7BFF), 1,
        ),
        IconOption(
            AppIcons.ids[2], "IconPrism", "Prism",
            "Faceted triangle badge on midnight blue",
            Color(0xFF6FA8FF), 2,
        ),
        IconOption(
            AppIcons.ids[3], "IconMono", "Mono",
            "Black and white hexagon for minimal setups",
            Color(0xFFCFCFCF), 3,
        ),
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        ScreenTopBar(title = "App icon", onBack = onBack)
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(options) { option ->
                val selected = current == ".${option.alias}"
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .springClickable(pressedScale = 0.98f) {
                            applyIcon(context, option.alias)
                            onIconSelected(option.id)
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        IconPreview(option)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(option.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        RadioButton(selected = selected, onClick = {
                            applyIcon(context, option.alias)
                            onIconSelected(option.id)
                        })
                    }
                }
            }
            item {
                Text(
                    "Switching icons updates the launcher entry immediately. Some launchers " +
                        "cache icons until the next restart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(6.dp),
                )
            }
        }
    }
}

@Composable
private fun IconPreview(option: IconOption) {
    Box(
        Modifier
            .size(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (option.shape == 3) {
                    Brush.linearGradient(listOf(Color(0xFF141414), Color(0xFF2B2B2B)))
                } else {
                    Brush.linearGradient(listOf(option.accent.copy(alpha = 0.9f), option.accent.copy(alpha = 0.45f)))
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(40.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f
            when (option.shape) {
                1 -> drawCircle(Color.White, radius = r * 0.72f, style = androidx.compose.ui.graphics.drawscope.Stroke(5f), center = Offset(cx, cy))
                2 -> {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx, cy - r * 0.8f)
                        lineTo(cx + r * 0.78f, cy + r * 0.65f)
                        lineTo(cx - r * 0.78f, cy + r * 0.65f)
                        close()
                    }
                    drawPath(path, Color.White)
                }
                3 -> drawCircle(Color(0xFF2B2B2B), radius = r * 0.8f, center = Offset(cx, cy))
            }
        }
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ScreenTopBar(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

/** Finds which launcher alias is currently enabled. */
private fun currentIconAlias(context: Context): String {
    val pm = context.packageManager
    return listOf("IconDefault", "IconAurora", "IconPrism", "IconMono").firstOrNull { alias ->
        pm.getComponentEnabledSetting(ComponentName(context, "${context.packageName}.$alias")) ==
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }?.let { ".$it" } ?: ".IconDefault"
}

/**
 * Enables the requested launcher alias, then disables the other three. Enabling first
 * guarantees the app always has a launcher entry mid-switch.
 */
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
