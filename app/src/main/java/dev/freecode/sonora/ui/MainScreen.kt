package dev.freecode.sonora.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.freecode.sonora.data.model.Album
import dev.freecode.sonora.data.model.Artist
import dev.freecode.sonora.data.model.Playlist
import dev.freecode.sonora.data.model.Song
import dev.freecode.sonora.ui.components.MiniPlayer
import dev.freecode.sonora.ui.screens.AlbumDetailScreen
import dev.freecode.sonora.ui.screens.AlbumsScreen
import dev.freecode.sonora.ui.screens.ArtistDetailScreen
import dev.freecode.sonora.ui.screens.ArtistsScreen
import dev.freecode.sonora.ui.screens.ConfirmDeleteDialog
import dev.freecode.sonora.ui.screens.NowPlayingScreen
import dev.freecode.sonora.ui.screens.PlaylistDetailScreen
import dev.freecode.sonora.ui.screens.PlaylistNameDialog
import dev.freecode.sonora.ui.screens.PlaylistPickerSheet
import dev.freecode.sonora.ui.screens.PlaylistsScreen
import dev.freecode.sonora.ui.screens.QueueSheet
import dev.freecode.sonora.ui.screens.SearchScreen
import dev.freecode.sonora.ui.screens.SleepTimerSheet
import dev.freecode.sonora.ui.screens.SongsScreen
import dev.freecode.sonora.ui.screens.SortBottomSheet
import dev.freecode.sonora.ui.viewmodel.LibraryViewModel
import dev.freecode.sonora.ui.viewmodel.PlayerViewModel

private enum class LibraryTab(val label: String, val icon: ImageVector) {
    SONGS("Songs", Icons.Rounded.LibraryMusic),
    ALBUMS("Albums", Icons.Rounded.Album),
    ARTISTS("Artists", Icons.Rounded.Person),
    PLAYLISTS("Playlists", Icons.Rounded.QueueMusic),
}

private sealed interface DetailRoute {
    data class AlbumDetail(val id: Long) : DetailRoute
    data class ArtistDetail(val id: Long) : DetailRoute
    data class PlaylistDetail(val id: Long) : DetailRoute
}

@Composable
fun MainScreen() {
    val libraryViewModel: LibraryViewModel = hiltViewModel()
    val playerViewModel: PlayerViewModel = hiltViewModel()
    val context = LocalContext.current

    val uiState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle()
    val currentSong by playerViewModel.currentSong.collectAsStateWithLifecycle()
    val lyrics by playerViewModel.lyrics.collectAsStateWithLifecycle()
    val lyricsLoading by playerViewModel.lyricsLoading.collectAsStateWithLifecycle()
    val isFavorite by playerViewModel.isFavorite.collectAsStateWithLifecycle()
    val playCount by playerViewModel.currentPlayCount.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    var detail by remember { mutableStateOf<DetailRoute?>(null) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }
    var deleteTarget by remember { mutableStateOf<Playlist?>(null) }

    val playSongs: (List<Song>, Int) -> Unit = { songs, index ->
        if (songs.isNotEmpty()) playerViewModel.play(songs, index)
    }
    val shuffleSongs: (List<Song>) -> Unit = { songs ->
        if (songs.isNotEmpty()) {
            playerViewModel.play(songs, 0)
            if (!playerState.shuffle) playerViewModel.toggleShuffle()
        }
    }
    val openAlbum: (Album) -> Unit = { album ->
        detail = DetailRoute.AlbumDetail(album.id)
        showSearch = false
    }
    val openArtist: (Artist) -> Unit = { artist ->
        detail = DetailRoute.ArtistDetail(artist.id)
        showSearch = false
    }
    val openPlaylist: (Playlist) -> Unit = { playlist ->
        detail = DetailRoute.PlaylistDetail(playlist.id)
        showSearch = false
    }

    BackHandler(enabled = showNowPlaying) { showNowPlaying = false }
    BackHandler(enabled = detail != null) { detail = null }
    BackHandler(enabled = showSearch) { showSearch = false }

    val onSongClick: (List<Song>, Int) -> Unit = playSongs
    val onFavorite: (Song) -> Unit = { libraryViewModel.toggleFavorite(it.id) }
    val onPlayNext: (Song) -> Unit = { playerViewModel.playNext(it) }
    val onAddToQueue: (Song) -> Unit = { playerViewModel.addToQueue(listOf(it)) }
    val onAddToPlaylist: (Song) -> Unit = { pickerSong = it }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Column {
                    MiniPlayer(
                        state = playerState,
                        onExpand = { showNowPlaying = true },
                        onPlayPause = playerViewModel::togglePlayPause,
                        onNext = playerViewModel::next,
                    )
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        LibraryTab.entries.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (LibraryTab.entries[selectedTab]) {
                    LibraryTab.SONGS -> SongsScreen(
                        state = uiState,
                        onSongClick = onSongClick,
                        onFavoriteClick = onFavorite,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist,
                        onSearchClick = { showSearch = true },
                        onSortClick = { showSortSheet = true },
                        onRefresh = libraryViewModel::refresh,
                    )
                    LibraryTab.ALBUMS -> AlbumsScreen(
                        state = uiState,
                        onAlbumClick = openAlbum,
                        onSearchClick = { showSearch = true },
                        onRefresh = libraryViewModel::refresh,
                    )
                    LibraryTab.ARTISTS -> ArtistsScreen(
                        state = uiState,
                        onArtistClick = openArtist,
                        onSearchClick = { showSearch = true },
                        onRefresh = libraryViewModel::refresh,
                    )
                    LibraryTab.PLAYLISTS -> PlaylistsScreen(
                        state = uiState,
                        onPlaylistClick = openPlaylist,
                        onCreatePlaylist = {
                            createForSong = null
                            showCreatePlaylist = true
                        },
                        onSearchClick = { showSearch = true },
                        onRefresh = libraryViewModel::refresh,
                    )
                }
            }
        }

        if (showSearch) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(Modifier.statusBarsPadding()) {
                    SearchScreen(
                        query = uiState.query,
                        onQueryChange = libraryViewModel::setQuery,
                        results = remember(uiState.query, uiState.songs, uiState.albums, uiState.artists) {
                            uiState.search(uiState.query)
                        },
                        isFavorite = uiState::isFavorite,
                        isCurrentSong = { it == playerState.currentSongId },
                        onBack = { showSearch = false },
                        onSongClick = onSongClick,
                        onAlbumClick = openAlbum,
                        onArtistClick = openArtist,
                        onFavorite = onFavorite,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist,
                    )
                }
            }
        }

        detail?.let { route ->
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(Modifier.statusBarsPadding()) {
                    when (route) {
                        is DetailRoute.AlbumDetail -> {
                            val album = uiState.albums.firstOrNull { it.id == route.id }
                            if (album != null) {
                                AlbumDetailScreen(
                                    album = album,
                                    isFavorite = uiState::isFavorite,
                                    isCurrentSong = { it == playerState.currentSongId },
                                    onBack = { detail = null },
                                    onPlay = playSongs,
                                    onShuffle = shuffleSongs,
                                    onFavorite = onFavorite,
                                    onPlayNext = onPlayNext,
                                    onAddToQueue = onAddToQueue,
                                    onAddToPlaylist = onAddToPlaylist,
                                )
                            } else {
                                LaunchedEffect(route.id) { detail = null }
                            }
                        }
                        is DetailRoute.ArtistDetail -> {
                            val artist = uiState.artists.firstOrNull { it.id == route.id }
                            if (artist != null) {
                                ArtistDetailScreen(
                                    artist = artist,
                                    isFavorite = uiState::isFavorite,
                                    isCurrentSong = { it == playerState.currentSongId },
                                    onBack = { detail = null },
                                    onPlay = playSongs,
                                    onShuffle = shuffleSongs,
                                    onAlbumClick = openAlbum,
                                    onFavorite = onFavorite,
                                    onPlayNext = onPlayNext,
                                    onAddToQueue = onAddToQueue,
                                    onAddToPlaylist = onAddToPlaylist,
                                )
                            } else {
                                LaunchedEffect(route.id) { detail = null }
                            }
                        }
                        is DetailRoute.PlaylistDetail -> {
                            val playlist = uiState.playlists.firstOrNull { it.id == route.id }
                            if (playlist != null) {
                                PlaylistDetailHost(
                                    playlist = playlist,
                                    uiState = uiState,
                                    libraryViewModel = libraryViewModel,
                                    currentSongId = playerState.currentSongId,
                                    onBack = { detail = null },
                                    onPlay = playSongs,
                                    onShuffle = shuffleSongs,
                                    onFavorite = onFavorite,
                                    onPlayNext = onPlayNext,
                                    onAddToQueue = onAddToQueue,
                                    onAddToPlaylist = onAddToPlaylist,
                                    onRename = { renameTarget = playlist },
                                    onDelete = { deleteTarget = playlist },
                                )
                            } else {
                                LaunchedEffect(route.id) { detail = null }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showNowPlaying && playerState.hasTrack,
            enter = slideInVertically(animationSpec = tween(320), initialOffsetY = { it }),
            exit = slideOutVertically(animationSpec = tween(260), targetOffsetY = { it }),
        ) {
            NowPlayingScreen(
                state = playerState,
                song = currentSong,
                lyrics = lyrics,
                lyricsLoading = lyricsLoading,
                isFavorite = isFavorite,
                playCount = playCount,
                onCollapse = { showNowPlaying = false },
                onPlayPause = playerViewModel::togglePlayPause,
                onNext = playerViewModel::next,
                onPrevious = playerViewModel::previous,
                onSeek = playerViewModel::seekToFraction,
                onShuffle = playerViewModel::toggleShuffle,
                onRepeat = playerViewModel::cycleRepeat,
                onToggleFavorite = playerViewModel::toggleFavorite,
                onOpenQueue = { showQueue = true },
                onOpenSleepTimer = { showSleepSheet = true },
                onSeekToLyric = playerViewModel::seekTo,
            )
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            current = uiState.sort,
            onSelect = {
                libraryViewModel.setSort(it)
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false },
        )
    }

    if (showSleepSheet) {
        SleepTimerSheet(
            onSelect = { minutes ->
                playerViewModel.setSleepTimer(minutes)
                showSleepSheet = false
                val message = when (minutes) {
                    0 -> "Sleep timer off"
                    -1 -> "Playback will pause at the end of this track"
                    else -> "Sleep timer set for $minutes minutes"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showSleepSheet = false },
        )
    }

    if (showQueue) {
        QueueSheet(
            queue = playerState.queue,
            currentIndex = playerState.currentIndex,
            onDismiss = { showQueue = false },
            onPlayItem = { index -> playerViewModel.playQueueItem(index) },
            onMove = { from, to -> playerViewModel.moveQueueItem(from, to) },
            onRemove = { index -> playerViewModel.removeQueueItem(index) },
        )
    }

    pickerSong?.let { song ->
        PlaylistPickerSheet(
            playlists = uiState.playlists,
            onSelect = { playlist ->
                libraryViewModel.addToPlaylist(playlist.id, song.id)
                pickerSong = null
                Toast.makeText(context, "Added to ${playlist.name}", Toast.LENGTH_SHORT).show()
            },
            onCreateNew = {
                pickerSong = null
                createForSong = song
                showCreatePlaylist = true
            },
            onDismiss = { pickerSong = null },
        )
    }

    if (showCreatePlaylist) {
        PlaylistNameDialog(
            title = "New playlist",
            confirmLabel = "Create",
            onConfirm = { name ->
                val song = createForSong
                libraryViewModel.createPlaylist(name) { newId ->
                    song?.let { libraryViewModel.addToPlaylist(newId, it.id) }
                }
                showCreatePlaylist = false
                createForSong = null
            },
            onDismiss = {
                showCreatePlaylist = false
                createForSong = null
            },
        )
    }

    renameTarget?.let { playlist ->
        PlaylistNameDialog(
            title = "Rename playlist",
            initialName = playlist.name,
            confirmLabel = "Rename",
            onConfirm = { name ->
                libraryViewModel.renamePlaylist(playlist.id, name)
                renameTarget = null
            },
            onDismiss = { renameTarget = null },
        )
    }

    deleteTarget?.let { playlist ->
        ConfirmDeleteDialog(
            playlistName = playlist.name,
            onConfirm = {
                libraryViewModel.deletePlaylist(playlist.id)
                if (detail == DetailRoute.PlaylistDetail(playlist.id)) detail = null
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun PlaylistDetailHost(
    playlist: Playlist,
    uiState: dev.freecode.sonora.ui.viewmodel.LibraryUiState,
    libraryViewModel: LibraryViewModel,
    currentSongId: Long?,
    onBack: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val songs = if (playlist.isSmart) {
        uiState.songsFor(playlist)
    } else {
        val flow = remember(playlist.id) { libraryViewModel.playlistSongs(playlist.id) }
        flow.collectAsStateWithLifecycle(initialValue = emptyList()).value
    }

    PlaylistDetailScreen(
        playlist = playlist,
        songs = songs,
        isFavorite = uiState::isFavorite,
        isCurrentSong = { it == currentSongId },
        onBack = onBack,
        onPlay = onPlay,
        onShuffle = onShuffle,
        onFavorite = onFavorite,
        onPlayNext = onPlayNext,
        onAddToQueue = onAddToQueue,
        onAddToPlaylist = onAddToPlaylist,
        onRemoveFromPlaylist = if (playlist.isSmart) {
            null
        } else {
            { song -> libraryViewModel.removeFromPlaylist(playlist.id, song.id) }
        },
        onRename = if (playlist.isSmart) null else onRename,
        onDelete = if (playlist.isSmart) null else onDelete,
    )
}
