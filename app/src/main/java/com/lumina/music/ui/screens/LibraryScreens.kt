package com.lumina.music.ui.screens

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumina.music.data.model.Album
import com.lumina.music.data.model.Artist
import com.lumina.music.data.model.LibrarySort
import com.lumina.music.data.model.Playlist
import com.lumina.music.data.model.Song
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.components.ArtistAvatar
import com.lumina.music.ui.components.EmptyState
import com.lumina.music.ui.components.PlaylistCover
import com.lumina.music.ui.components.SongRow
import com.lumina.music.ui.motion.springClickable
import com.lumina.music.ui.motion.staggeredEntrance
import com.lumina.music.ui.util.asTotalDuration
import com.lumina.music.ui.util.pluralize
import com.lumina.music.ui.viewmodel.LibraryUiState
import kotlinx.coroutines.launch

@Composable
fun LibraryHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    sort: LibrarySort? = null,
    onSortClick: (() -> Unit)? = null,
    onRefreshClick: (() -> Unit)? = null,
) {
    Column(modifier.padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (onRefreshClick != null) {
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh library")
                }
            }
            IconButton(onClick = onSearchClick) {
                Icon(EchoIcons.Search, contentDescription = "Search")
            }
            IconButton(onClick = onSettingsClick) {
                Icon(EchoIcons.Settings, contentDescription = "Settings")
            }
        }
        if (sort != null && onSortClick != null) {
            Spacer(Modifier.height(10.dp))
            AssistChip(
                onClick = onSortClick,
                label = { Text("Sort: ${sort.label}") },
                leadingIcon = { Icon(Icons.Rounded.Sort, contentDescription = null, modifier = Modifier.size(18.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            )
        }
    }
}

@Composable
fun SongsScreen(
    state: LibraryUiState,
    onSongClick: (List<Song>, Int) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onRefresh: () -> Unit,
    onSettingsClick: () -> Unit,
    showHeader: Boolean = true,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val songs = state.songs
    val indexSections = remember(songs) { letterSections(songs) }
    val totalDuration = remember(songs) { songs.sumOf { it.durationMs } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 0.dp, bottom = 168.dp),
        ) {
            if (showHeader) item(key = "header") {
                LibraryHeader(
                    title = "Songs",
                    subtitle = if (songs.isEmpty()) {
                        "Your local library"
                    } else {
                        "${pluralize(songs.size, "song")} · ${totalDuration.asTotalDuration()}"
                    },
                    onSearchClick = onSearchClick,
                    onSettingsClick = onSettingsClick,
                    sort = state.sort,
                    onSortClick = onSortClick,
                    onRefreshClick = onRefresh,
                )
            }
            if (songs.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = EchoIcons.Library,
                        title = "No songs yet",
                        message = "Audio files in your device library (MP3, FLAC, WAV, OGG, M4A) will appear here.",
                    )
                }
            }
            itemsIndexed(
                items = songs,
                key = { _, song -> song.id },
                contentType = { _, _ -> "song" },
            ) { index, song ->
                SongRow(
                    song = song,
                    isFavorite = state.isFavorite(song.id),
                    onClick = { onSongClick(songs, index) },
                    onFavoriteClick = { onFavoriteClick(song) },
                    onPlayNext = { onPlayNext(song) },
                    onAddToQueue = { onAddToQueue(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                )
            }
        }
        if (songs.size > 30 && state.sort == LibrarySort.TITLE && indexSections.size > 3) {
            AlphabetScroller(
                sections = indexSections,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp, top = 90.dp, bottom = 24.dp),
                onJump = { itemIndex ->
                    scope.launch { listState.scrollToItem(itemIndex + 1) }
                },
            )
        }
    }
}

private fun letterSections(songs: List<Song>): List<Pair<Char, Int>> {
    val seen = LinkedHashMap<Char, Int>()
    songs.forEachIndexed { index, song ->
        val letter = song.title.trim().firstOrNull()?.uppercaseChar() ?: '#'
        if (!seen.containsKey(letter)) seen[letter] = index
    }
    return seen.map { it.key to it.value }
}

@Composable
private fun AlphabetScroller(
    sections: List<Pair<Char, Int>>,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var heightPx by remember { mutableIntStateOf(1) }
    var active by remember { mutableStateOf<Char?>(null) }
    val letters = remember(sections) { sections.map { it.first } }

    fun pick(y: Float) {
        val index = ((y / heightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
        active = letters[index]
        onJump(sections[index].second)
    }

    Column(
        modifier = modifier
            .width(26.dp)
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(sections) {
                detectVerticalDragGestures(
                    onDragStart = { pick(it.y) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        pick(change.position.y)
                    },
                    onDragEnd = { active = null },
                    onDragCancel = { active = null },
                )
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { letter ->
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (active == letter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AlbumsScreen(
    state: LibraryUiState,
    onAlbumClick: (Album) -> Unit,
    onSearchClick: () -> Unit,
    onRefresh: () -> Unit,
    onSettingsClick: () -> Unit,
    showHeader: Boolean = true,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 168.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (showHeader) item(span = { GridItemSpan(maxLineSpan) }) {
            LibraryHeader(
                title = "Albums",
                subtitle = pluralize(state.albums.size, "album"),
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
                onRefreshClick = onRefresh,
                modifier = Modifier.padding(start = 4.dp, end = 0.dp),
            )
        }
        if (state.albums.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    icon = Icons.Rounded.Album,
                    title = "No albums",
                    message = "Albums are grouped from the audio files on this device.",
                )
            }
        }
        items(
            items = state.albums,
            key = { it.id },
            contentType = { "album" },
        ) { album ->
            AlbumCard(album = album, onClick = { onAlbumClick(album) })
        }
    }
}

@Composable
private fun AlbumCard(album: Album, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .springClickable(pressedScale = 0.96f, onClick = onClick),
    ) {
        AlbumArt(
            contentUri = album.songs.firstOrNull()?.contentUri ?: album.artUri,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = MaterialTheme.shapes.large,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = album.artist.ifBlank { "Unknown artist" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ArtistsScreen(
    state: LibraryUiState,
    onArtistClick: (Artist) -> Unit,
    onSearchClick: () -> Unit,
    onRefresh: () -> Unit,
    onSettingsClick: () -> Unit,
    showHeader: Boolean = true,
) {
    LazyColumn(contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 168.dp)) {
        if (showHeader) item {
            LibraryHeader(
                title = "Artists",
                subtitle = pluralize(state.artists.size, "artist"),
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
                onRefreshClick = onRefresh,
            )
        }
        if (state.artists.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Rounded.Person,
                    title = "No artists",
                    message = "Artist names are read from your audio files' metadata.",
                )
            }
        }
        itemsIndexed(
            items = state.artists,
            key = { _, artist -> artist.id },
            contentType = { _, _ -> "artist" },
        ) { index, artist ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index)
                    .springClickable(pressedScale = 0.97f) { onArtistClick(artist) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                ArtistAvatar(
                    contentUri = artist.songs.firstOrNull()?.contentUri,
                    modifier = Modifier.size(54.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${pluralize(artist.albumCount, "album")} · ${pluralize(artist.songCount, "song")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun PlaylistsScreen(
    state: LibraryUiState,
    onPlaylistClick: (Playlist) -> Unit,
    onCreatePlaylist: () -> Unit,
    onSearchClick: () -> Unit,
    onRefresh: () -> Unit,
    onSettingsClick: () -> Unit,
    showHeader: Boolean = true,
) {
    val smart = state.playlists.filter { it.isSmart }
    val custom = state.playlists.filter { !it.isSmart }
    LazyColumn(contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 168.dp)) {
        if (showHeader) item {
            LibraryHeader(
                title = "Playlists",
                subtitle = "Made on this device",
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
                onRefreshClick = onRefresh,
            )
        }
        items(
            items = smart,
            key = { it.id },
            contentType = { "playlist" },
        ) { playlist ->
            PlaylistRow(playlist = playlist, onClick = { onPlaylistClick(playlist) })
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 22.dp, bottom = 4.dp),
            ) {
                Text(
                    text = "Your playlists",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCreatePlaylist) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create playlist")
                }
            }
        }
        if (custom.isEmpty()) {
            item {
                Text(
                    text = "Create a playlist and add songs from the track menu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }
        items(
            items = custom,
            key = { it.id },
            contentType = { "playlist" },
        ) { playlist ->
            PlaylistRow(playlist = playlist, onClick = { onPlaylistClick(playlist) })
        }
    }
}

@Composable
private fun PlaylistRow(playlist: Playlist, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .springClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        PlaylistCover(playlist = playlist, modifier = Modifier.size(54.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralize(playlist.trackCount, "song"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Library tab: segmented pill switcher over the existing Songs / Albums / Artists / Playlists lists. */
@Composable
fun LibraryHubScreen(
    state: LibraryUiState,
    onSongClick: (List<Song>, Int) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onCreatePlaylist: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRefresh: () -> Unit,
) {
    var tab by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf("Songs", "Albums", "Artists", "Playlists")
    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 10.dp, top = 16.dp, bottom = 4.dp),
        ) {
            Text(
                "Library",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onSearchClick) {
                Icon(EchoIcons.Search, contentDescription = "Search")
            }
            IconButton(onClick = onSettingsClick) {
                Icon(EchoIcons.Settings, contentDescription = "Settings")
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
        ) {
            labels.forEachIndexed { index, label ->
                val active = tab == index
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (active) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .springClickable(pressedScale = 0.95f) { tab = index },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 9.dp),
                    )
                }
            }
        }
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> SongsScreen(
                    state = state,
                    onSongClick = onSongClick,
                    onFavoriteClick = onFavoriteClick,
                    onPlayNext = onPlayNext,
                    onAddToQueue = onAddToQueue,
                    onAddToPlaylist = onAddToPlaylist,
                    onSearchClick = onSearchClick,
                    onSortClick = onSortClick,
                    onRefresh = onRefresh,
                    onSettingsClick = onSettingsClick,
                    showHeader = false,
                )
                1 -> AlbumsScreen(
                    state = state,
                    onAlbumClick = onAlbumClick,
                    onSearchClick = onSearchClick,
                    onRefresh = onRefresh,
                    onSettingsClick = onSettingsClick,
                    showHeader = false,
                )
                2 -> ArtistsScreen(
                    state = state,
                    onArtistClick = onArtistClick,
                    onSearchClick = onSearchClick,
                    onRefresh = onRefresh,
                    onSettingsClick = onSettingsClick,
                    showHeader = false,
                )
                else -> PlaylistsScreen(
                    state = state,
                    onPlaylistClick = onPlaylistClick,
                    onCreatePlaylist = onCreatePlaylist,
                    onSearchClick = onSearchClick,
                    onRefresh = onRefresh,
                    onSettingsClick = onSettingsClick,
                    showHeader = false,
                )
            }
        }
    }
}
