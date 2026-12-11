package com.lumina.music.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.music.data.model.Album
import com.lumina.music.data.model.Artist
import com.lumina.music.data.model.Playlist
import com.lumina.music.data.model.Song
import com.lumina.music.data.settings.AppSettings
import com.lumina.music.data.settings.ThemeMode
import com.lumina.music.ui.components.MiniPlayer
import com.lumina.music.ui.components.NowPlayingHost
import com.lumina.music.ui.motion.Motion
import com.lumina.music.ui.screens.AlbumDetailScreen
import com.lumina.music.ui.screens.AlbumsScreen
import com.lumina.music.ui.screens.ArtistDetailScreen
import com.lumina.music.ui.screens.ArtistsScreen
import com.lumina.music.ui.screens.ConfirmDeleteDialog
import com.lumina.music.ui.screens.PlaylistDetailScreen
import com.lumina.music.ui.screens.PlaylistNameDialog
import com.lumina.music.ui.screens.PlaylistPickerSheet
import com.lumina.music.ui.screens.PlaylistsScreen
import com.lumina.music.ui.screens.QueueSheet
import com.lumina.music.ui.screens.SearchScreen
import com.lumina.music.ui.screens.SettingsScreen
import com.lumina.music.ui.screens.SleepTimerSheet
import com.lumina.music.ui.screens.SongsScreen
import com.lumina.music.ui.screens.SortBottomSheet
import com.lumina.music.ui.viewmodel.LibraryViewModel
import com.lumina.music.ui.viewmodel.PlayerViewModel
import kotlinx.coroutines.launch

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
fun MainScreen(
    settings: AppSettings,
    onDynamicColorChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val libraryViewModel: LibraryViewModel = hiltViewModel()
    val playerViewModel: PlayerViewModel = hiltViewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val uiState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle()
    val currentSong by playerViewModel.currentSong.collectAsStateWithLifecycle()
    val lyrics by playerViewModel.lyrics.collectAsStateWithLifecycle()
    val lyricsLoading by playerViewModel.lyricsLoading.collectAsStateWithLifecycle()
    val isFavorite by playerViewModel.isFavorite.collectAsStateWithLifecycle()
    val playCount by playerViewModel.currentPlayCount.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var detail by remember { mutableStateOf<DetailRoute?>(null) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }
    var deleteTarget by remember { mutableStateOf<Playlist?>(null) }

    // 0f = docked mini player, 1f = full Now Playing. Driven by drags and predictive back.
    val morph = remember { Animatable(0f) }
    val morphStarted by remember { derivedStateOf { morph.value > 0.012f } }
    val nowPlayingOpen by remember { derivedStateOf { morph.value > 0.985f } }
    val screenHeightPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }

    fun settle(expand: Boolean) {
        scope.launch {
            morph.animateTo(
                targetValue = if (expand) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Motion.SETTLE_DAMPING,
                    stiffness = Motion.SETTLE_STIFFNESS,
                ),
            )
        }
    }

    fun dragBy(deltaPx: Float) {
        scope.launch {
            val next = (morph.value - deltaPx / screenHeightPx).coerceIn(0f, 1f)
            morph.snapTo(next)
        }
    }

    // Predictive back peels the sheet down with the gesture instead of dismissing abruptly.
    PredictiveBackHandler(enabled = morphStarted) { backEvents ->
        try {
            backEvents.collect { event ->
                morph.snapTo((1f - event.progress).coerceIn(0f, 1f))
            }
            morph.animateTo(0f, spring(Motion.SETTLE_DAMPING, Motion.SETTLE_STIFFNESS))
        } finally {
            if (morph.value > 0.02f) {
                scope.launch { morph.animateTo(0f, spring(Motion.SETTLE_DAMPING, Motion.SETTLE_STIFFNESS)) }
            }
        }
    }

    BackHandler(enabled = showSettings && !morphStarted) { showSettings = false }
    BackHandler(enabled = detail != null && !morphStarted) { detail = null }
    BackHandler(enabled = showSearch && !morphStarted) { showSearch = false }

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
    val openSettings: () -> Unit = { showSettings = true }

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
                        onExpand = { settle(true) },
                        onPlayPause = playerViewModel::togglePlayPause,
                        onNext = playerViewModel::next,
                        surfaceAlpha = if (morphStarted) 0f else 1f,
                        onDragUp = { delta -> dragBy(delta) },
                        onDragFinished = { settle(morph.value > 0.3f) },
                    )
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        LibraryTab.entries.forEachIndexed { index, tab ->
                            val selected = selectedTab == index
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.1f else 1f,
                                animationSpec = spring(dampingRatio = 0.5f, stiffness = 620f),
                                label = "tab-icon",
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.985f)) togetherWith fadeOut(tween(160))
                },
                label = "tab-content",
            ) { tab ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (LibraryTab.entries[tab]) {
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
                            onSettingsClick = openSettings,
                        )
                        LibraryTab.ALBUMS -> AlbumsScreen(
                            state = uiState,
                            onAlbumClick = openAlbum,
                            onSearchClick = { showSearch = true },
                            onRefresh = libraryViewModel::refresh,
                            onSettingsClick = openSettings,
                        )
                        LibraryTab.ARTISTS -> ArtistsScreen(
                            state = uiState,
                            onArtistClick = openArtist,
                            onSearchClick = { showSearch = true },
                            onRefresh = libraryViewModel::refresh,
                            onSettingsClick = openSettings,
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
                            onSettingsClick = openSettings,
                        )
                    }
                }
            }
        }

        // Search: shared-axis slide from the end edge.
        AnimatedVisibility(
            visible = showSearch,
            enter = slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(240)),
            exit = slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)),
        ) {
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

        // Album / artist / playlist: Material shared-axis style push.
        AnimatedContent(
            targetState = detail,
            transitionSpec = {
                (slideInHorizontally(tween(340)) { it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(260)) { -it / 6 } + fadeOut(tween(200)))
            },
            label = "detail-route",
        ) { route ->
            if (route == null) {
                Box(Modifier.fillMaxSize())
            } else {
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
        }

        AnimatedVisibility(
            visible = showSettings,
            enter = slideInVertically(tween(340)) { it / 6 } + fadeIn(tween(240)),
            exit = slideOutVertically(tween(240)) { it / 8 } + fadeOut(tween(160)),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                SettingsScreen(
                    settings = settings,
                    library = uiState,
                    onBack = { showSettings = false },
                    onDynamicColorChange = onDynamicColorChange,
                    onThemeModeChange = onThemeModeChange,
                    onRefreshLibrary = libraryViewModel::refresh,
                )
            }
        }

        NowPlayingHost(
            progress = morph.value,
            state = playerState,
            song = currentSong,
            lyrics = lyrics,
            lyricsLoading = lyricsLoading,
            isFavorite = isFavorite,
            playCount = playCount,
            onCollapse = { settle(false) },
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
            onDragCollapse = { delta -> dragBy(delta) },
            onDragCollapseFinished = { settle(morph.value > 0.55f) },
        )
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
    uiState: com.lumina.music.ui.viewmodel.LibraryUiState,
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
