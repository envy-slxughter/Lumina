package com.lumina.music.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumina.music.data.model.Playlist
import com.lumina.music.data.model.Song
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.icons.EchoIcons
import com.lumina.music.ui.components.ArtistAvatar
import com.lumina.music.ui.components.EmptyState
import com.lumina.music.ui.components.SongRow
import com.lumina.music.ui.motion.springClickable
import com.lumina.music.ui.util.pluralize
import com.lumina.music.ui.viewmodel.LibraryUiState
import java.util.Calendar

@Composable
fun HomeScreen(
    state: LibraryUiState,
    onSongClick: (List<Song>, Int) -> Unit,
    onShuffleAll: () -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onOpenLibrary: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val recent = state.recentlyAdded.take(8)
    val onRepeat = state.mostPlayed.take(6)
    val playlists = state.playlists.take(6)

    LazyColumn(contentPadding = PaddingValues(bottom = 168.dp)) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 10.dp, top = 14.dp, bottom = 4.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        greeting,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "Lumina",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(onClick = onHistoryClick) {
                    Icon(
                        EchoIcons.History,
                        contentDescription = "History",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        EchoIcons.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                HeroAction(
                    icon = EchoIcons.Shuffle,
                    label = "Shuffle all",
                    primary = true,
                    onClick = onShuffleAll,
                    modifier = Modifier.weight(1f),
                )
                HeroAction(
                    icon = Icons.Rounded.Album,
                    label = "Library",
                    primary = false,
                    onClick = onOpenLibrary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (state.libraryIsEmpty) {
            item {
                EmptyState(
                    icon = Icons.Rounded.MusicNote,
                    title = "No music yet",
                    message = "Add audio files to this device, then rescan from More → Rescan device audio.",
                )
            }
        }

        if (recent.isNotEmpty()) {
            item { SectionHeader("Jump back in", "Recently added") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        items = recent,
                        key = { _, song -> "recent-${song.id}" },
                        contentType = { _, _ -> "recent" },
                    ) { index, song ->
                        Column(
                            modifier = Modifier
                                .width(132.dp)
                                .springClickable(pressedScale = 0.96f) { onSongClick(recent, index) },
                        ) {
                            AlbumArt(
                                contentUri = song.contentUri,
                                fallbackUri = song.albumArtUri,
                                modifier = Modifier.size(132.dp),
                                shape = RoundedCornerShape(22.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                song.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                song.displayArtist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (onRepeat.isNotEmpty()) {
            item { SectionHeader("On repeat", "Most played on this device") }
            itemsIndexed(
                items = onRepeat,
                key = { _, song -> "repeat-${song.id}" },
                contentType = { _, _ -> "song" },
            ) { index, song ->
                SongRow(
                    song = song,
                    isFavorite = state.isFavorite(song.id),
                    onClick = { onSongClick(onRepeat, index) },
                    onFavoriteClick = { onFavorite(song) },
                    onPlayNext = { onPlayNext(song) },
                    onAddToQueue = { onAddToQueue(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    index = index,
                )
            }
        }

        if (playlists.isNotEmpty()) {
            item { SectionHeader("Made on this device", "Playlists") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = playlists,
                        key = { "home-playlist-${it.id}" },
                        contentType = { "playlist" },
                    ) { playlist ->
                        PlaylistTile(playlist = playlist, onClick = { onPlayPlaylist(playlist) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, caption: String) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HeroAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .clip(CircleShape)
            .springClickable(pressedScale = 0.95f, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 15.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PlaylistTile(playlist: Playlist, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // Tonal containers, never saturated primary: the label on top must stay readable in
    // light, dark and AMOLED alike.
    val brush = when {
        playlist.name.contains("Fav", true) ->
            Brush.linearGradient(listOf(scheme.primaryContainer, scheme.tertiaryContainer))
        playlist.isSmart ->
            Brush.linearGradient(listOf(scheme.tertiaryContainer, scheme.secondaryContainer))
        else ->
            Brush.linearGradient(listOf(scheme.primaryContainer, scheme.secondaryContainer))
    }
    Box(
        Modifier
            .size(width = 148.dp, height = 86.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(brush)
            .springClickable(pressedScale = 0.96f, onClick = onClick)
            .padding(14.dp),
    ) {
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(
                playlist.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                pluralize(playlist.trackCount, "song"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
            )
        }
        Icon(
            if (playlist.name.contains("Fav", true)) EchoIcons.HeartFilled else Icons.Rounded.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(18.dp),
        )
    }
}

/** Explore is a local "radio" surface: stations are generated from the library itself. */
@Composable
fun ExploreScreen(
    state: LibraryUiState,
    onPlayStation: (List<Song>, String) -> Unit,
    onArtistClick: (com.lumina.music.data.model.Artist) -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val songs = state.songs
    val stations = remember(songs, state.stats) {
        val decades = songs.groupBy { (it.year / 10) * 10 }
            .filterKeys { it > 0 }
            .toSortedMap(compareByDescending { it })
            .entries
            .take(4)
            .map { (decade, list) -> Station("${decade}s", "${list.size} tracks", list.shuffled().take(40), EchoIcons.Radio) }
        val deepCuts = songs
            .filter { (state.stats[it.id]?.playCount ?: 0) <= 1 }
            .shuffled()
            .take(40)
        val liked = state.favorites.take(40)
        buildList {
            addAll(decades)
            if (deepCuts.size > 4) add(Station("Deep cuts", "Barely played tracks", deepCuts, Icons.Rounded.Star))
            if (liked.size > 2) add(Station("Favorites radio", "${liked.size} liked songs", liked, EchoIcons.HeartFilled))
            val fresh = songs.sortedByDescending { it.dateAdded }.take(40)
            if (fresh.size > 4) add(Station("Fresh arrivals", "Newest in your library", fresh, Icons.Rounded.MusicNote))
        }
    }
    val artists = state.artists.take(12)

    LazyColumn(contentPadding = PaddingValues(bottom = 168.dp)) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 4.dp)) {
                Text(
                    "Explore",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "Radio built from files on this device",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (songs.isEmpty()) {
            item {
                EmptyState(
                    icon = EchoIcons.Radio,
                    title = "No stations yet",
                    message = "Stations appear once the library has a few tracks.",
                )
            }
        }
        items(
            items = stations,
            key = { it.title },
            contentType = { "station" },
        ) { station ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        ),
                    )
                    .springClickable(pressedScale = 0.98f) {
                        onPlayStation(station.songs, station.title)
                    }
                    .padding(14.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            station.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(station.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        station.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(EchoIcons.Play, contentDescription = "Play station", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        if (artists.isNotEmpty()) {
            item {
                Text(
                    "Artists",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 24.dp, top = 22.dp, bottom = 10.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        items = artists,
                        key = { "explore-artist-${it.id}" },
                        contentType = { "artist" },
                    ) { artist ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(88.dp)
                                .springClickable(pressedScale = 0.95f) { onArtistClick(artist) },
                        ) {
                            ArtistAvatar(
                                contentUri = artist.songs.firstOrNull()?.contentUri,
                                modifier = Modifier.size(76.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                artist.name,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(CircleShape)
                        .springClickable(pressedScale = 0.95f, onClick = onOpenLibrary),
                ) {
                    Text(
                        "Browse the full library",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    )
                }
            }
        }
    }
}

private data class Station(
    val title: String,
    val subtitle: String,
    val songs: List<Song>,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)
