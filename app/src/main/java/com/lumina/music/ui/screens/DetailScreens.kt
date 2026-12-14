package com.lumina.music.ui.screens

import com.lumina.music.ui.icons.EchoIcons
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumina.music.data.model.Album
import com.lumina.music.data.model.Artist
import com.lumina.music.data.model.Playlist
import com.lumina.music.data.model.Song
import com.lumina.music.ui.components.AlbumArt
import com.lumina.music.ui.components.ArtistAvatar
import com.lumina.music.ui.components.EmptyState
import com.lumina.music.ui.components.PlaylistCover
import com.lumina.music.ui.components.SongRow
import com.lumina.music.ui.motion.springClickable
import com.lumina.music.ui.util.asTotalDuration
import com.lumina.music.ui.util.asTrackLength
import com.lumina.music.ui.util.pluralize
import androidx.compose.material.icons.rounded.QueueMusic

@Composable
fun DetailTopBar(
    onBack: () -> Unit,
    title: String = "",
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(EchoIcons.Back, contentDescription = "Back")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

private typealias SongClick = (List<Song>, Int) -> Unit

@Composable
fun AlbumDetailScreen(
    album: Album,
    isFavorite: (Long) -> Boolean,
    isCurrentSong: (Long) -> Boolean,
    onBack: () -> Unit,
    onPlay: SongClick,
    onShuffle: (List<Song>) -> Unit,
    onFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 168.dp)) {
        item {
            DetailTopBar(onBack = onBack, title = "Album")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            ) {
                AlbumArt(
                    contentUri = album.songs.firstOrNull()?.contentUri ?: album.artUri,
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f),
                    shape = MaterialTheme.shapes.extraLarge,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = album.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${pluralize(album.songCount, "song")} · ${album.durationMs.asTotalDuration()}" +
                        if (album.year > 0) " · ${album.year}" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onPlay(album.songs, 0) }, modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Play, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play")
                    }
                    FilledTonalButton(onClick = { onShuffle(album.songs) }, modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        itemsIndexed(album.songs, key = { _, song -> song.id }) { index, song ->
            SongRow(
                song = song,
                isFavorite = isFavorite(song.id),
                highlighted = isCurrentSong(song.id),
                onClick = { onPlay(album.songs, index) },
                onFavoriteClick = { onFavorite(song) },
                onPlayNext = { onPlayNext(song) },
                onAddToQueue = { onAddToQueue(song) },
                onAddToPlaylist = { onAddToPlaylist(song) },
            )
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    isFavorite: (Long) -> Boolean,
    isCurrentSong: (Long) -> Boolean,
    onBack: () -> Unit,
    onPlay: SongClick,
    onShuffle: (List<Song>) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
) {
    val albums = remember(artist) {
        artist.songs.groupBy { it.albumId }.map { (_, songs) ->
            Album(
                id = songs.first().albumId,
                title = songs.first().displayAlbum,
                artist = artist.name,
                year = songs.maxOfOrNull { it.year } ?: 0,
                songCount = songs.size,
                artUri = songs.firstNotNullOfOrNull { it.albumArtUri },
                songs = songs.sortedBy { it.trackNumber },
            )
        }.sortedWith(compareBy<Album> { it.title.lowercase() })
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 168.dp)) {
        item {
            DetailTopBar(onBack = onBack, title = "Artist")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            ) {
                ArtistAvatar(
                    contentUri = artist.songs.firstOrNull()?.contentUri,
                    modifier = Modifier.size(170.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${pluralize(artist.albumCount, "album")} · ${pluralize(artist.songCount, "song")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onPlay(artist.songs, 0) }, modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Play, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play")
                    }
                    FilledTonalButton(onClick = { onShuffle(artist.songs) }, modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (albums.isNotEmpty()) {
                Text(
                    text = "Albums",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        }
        items(albums, key = { "album-${it.id}" }) { album ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .springClickable(pressedScale = 0.98f) { onAlbumClick(album) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                AlbumArt(
                    contentUri = album.songs.firstOrNull()?.contentUri ?: album.artUri,
                    modifier = Modifier.size(52.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(album.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (album.year > 0) "${album.year} · ${pluralize(album.songCount, "song")}" else pluralize(album.songCount, "song"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Text(
                text = "Songs",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
        itemsIndexed(artist.songs, key = { _, song -> "song-${song.id}" }) { index, song ->
            SongRow(
                song = song,
                isFavorite = isFavorite(song.id),
                highlighted = isCurrentSong(song.id),
                onClick = { onPlay(artist.songs, index) },
                onFavoriteClick = { onFavorite(song) },
                onPlayNext = { onPlayNext(song) },
                onAddToQueue = { onAddToQueue(song) },
                onAddToPlaylist = { onAddToPlaylist(song) },
            )
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    songs: List<Song>,
    isFavorite: (Long) -> Boolean,
    isCurrentSong: (Long) -> Boolean,
    onBack: () -> Unit,
    onPlay: SongClick,
    onShuffle: (List<Song>) -> Unit,
    onFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onRemoveFromPlaylist: ((Song) -> Unit)? = null,
    onRename: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val totalDuration = remember(songs) { songs.sumOf { it.durationMs } }
    LazyColumn(contentPadding = PaddingValues(bottom = 168.dp)) {
        item {
            DetailTopBar(onBack = onBack, title = playlist.name) {
                if (onRename != null || onDelete != null) {
                    var menuOpen by remember { mutableStateOf(false) }
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Playlist options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (onRename != null) {
                            DropdownMenuItem(
                                text = { Text("Rename playlist") },
                                onClick = {
                                    menuOpen = false
                                    onRename()
                                },
                            )
                        }
                        if (onDelete != null) {
                            DropdownMenuItem(
                                text = { Text("Delete playlist") },
                                onClick = {
                                    menuOpen = false
                                    onDelete()
                                },
                            )
                        }
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            ) {
                PlaylistCover(
                    playlist = playlist,
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .aspectRatio(1f),
                    shape = MaterialTheme.shapes.extraLarge,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${pluralize(songs.size, "song")} · ${totalDuration.asTotalDuration()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onPlay(songs, 0) }, enabled = songs.isNotEmpty(), modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Play, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play")
                    }
                    FilledTonalButton(onClick = { onShuffle(songs) }, enabled = songs.isNotEmpty(), modifier = Modifier.weight(1f)) {
                        Icon(EchoIcons.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (songs.isEmpty()) {
            item {
                EmptyState(
                    icon = EchoIcons.Queue,
                    title = "Nothing here yet",
                    message = if (playlist.isSmart) {
                        "Songs you favorite or play will show up here."
                    } else {
                        "Use a song's menu and choose “Add to playlist”."
                    },
                )
            }
        }
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            SongRow(
                song = song,
                isFavorite = isFavorite(song.id),
                highlighted = isCurrentSong(song.id),
                trailingLabel = if (onRemoveFromPlaylist != null) null else song.durationMs.asTrackLength(),
                onClick = { onPlay(songs, index) },
                onFavoriteClick = { onFavorite(song) },
                onPlayNext = { onPlayNext(song) },
                onAddToQueue = { onAddToQueue(song) },
                onAddToPlaylist = { onAddToPlaylist(song) },
            )
            if (onRemoveFromPlaylist != null) {
                Text(
                    text = "Remove from playlist",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onRemoveFromPlaylist(song) }
                        .padding(start = 76.dp, bottom = 6.dp),
                )
            }
        }
    }
}
