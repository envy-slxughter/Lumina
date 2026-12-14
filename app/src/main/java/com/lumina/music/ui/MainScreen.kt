package com.lumina.music.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
import com.lumina.music.data.settings.LyricsAlignment
import com.lumina.music.data.settings.PlayPauseShapes
import com.lumina.music.data.settings.ThemeStyle
import com.lumina.music.ui.components.FloatingNavPill
import com.lumina.music.ui.components.MiniPlayer
import com.lumina.music.ui.components.NavItem
import com.lumina.music.ui.icons.EchoIcons
import com.lumina.music.ui.components.NowPlayingHost
import com.lumina.music.ui.components.SheetSpring
import com.lumina.music.ui.screens.AlbumDetailScreen
import com.lumina.music.ui.screens.AppIconScreen
import com.lumina.music.ui.screens.ArtistDetailScreen
import com.lumina.music.ui.screens.ConfirmDeleteDialog
import com.lumina.music.ui.screens.EqualizerScreen
import com.lumina.music.ui.screens.ExploreScreen
import com.lumina.music.ui.screens.HomeScreen
import com.lumina.music.ui.screens.LibraryHubScreen
import com.lumina.music.ui.screens.MoreScreen
import com.lumina.music.ui.screens.PlaylistDetailScreen
import com.lumina.music.ui.screens.PlaylistNameDialog
import com.lumina.music.ui.screens.PlaylistPickerSheet
import com.lumina.music.ui.screens.QueueSheet
import com.lumina.music.ui.screens.SearchScreen
import com.lumina.music.ui.screens.SortBottomSheet
import com.lumina.music.ui.util.fallbackTonalColors
import com.lumina.music.ui.util.rememberTonalColors
import com.lumina.music.ui.viewmodel.LibraryViewModel
import com.lumina.music.ui.viewmodel.PlayerViewModel
import kotlinx.coroutines.launch

private enum class Section(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    LIBRARY("Library"),
    MORE("More"),
}

private sealed interface DetailRoute {
    data class AlbumDetail(val id: Long) : DetailRoute
    data class ArtistDetail(val id: Long) : DetailRoute
    data class PlaylistDetail(val id: Long) : DetailRoute
}

private sealed interface SettingsRoute {
    data object Icons : SettingsRoute
    data object Equalizer : SettingsRoute
}

@Composable
fun MainScreen(
    settings: AppSettings,
    darkTheme: Boolean,
    onThemeStyle: (ThemeStyle) -> Unit,
    onDynamicNowPlaying: (Boolean) -> Unit,
    onPlayPauseShape: (String) -> Unit,
    onAnimationSpeed: (Float) -> Unit,
    onLyricsAlignment: (String) -> Unit,
    onLyricsFontScale: (Float) -> Unit,
    onEqEnabled: (Boolean) -> Unit,
    onEqPreset: (String) -> Unit,
    onEqKnobs: (Int, Int, Int) -> Unit,
    onAppIcon: (String) -> Unit,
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
    val audioInfo by playerViewModel.audioInfo.collectAsStateWithLifecycle()
    val palette = rememberTonalColors(playerState.currentSongId, playerState.artworkUri)
        ?: fallbackTonalColors(darkTheme)

    var sectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var detail by remember { mutableStateOf<DetailRoute?>(null) }
    var settingsRoute by remember { mutableStateOf<SettingsRoute?>(null) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }
    var deleteTarget by remember { mutableStateOf<Playlist?>(null) }

    val morph = remember { Animatable(0f) }
    val morphStarted by remember { derivedStateOf { morph.value > 0.012f } }
    val screenHeightPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }

    fun settle(expand: Boolean) {
        scope.launch {
            morph.animateTo(
                targetValue = if (expand) 1f else 0f,
                animationSpec = SheetSpring,
            )
        }
    }

    fun dragBy(deltaPx: Float) {
        scope.launch {
            val next = (morph.value - deltaPx / screenHeightPx).coerceIn(0f, 1f)
            morph.snapTo(next)
        }
    }

    PredictiveBackHandler(enabled = morphStarted) { events ->
        try {
            events.collect { event -> morph.snapTo((1f - event.progress).coerceIn(0f, 1f)) }
            morph.animateTo(0f, SheetSpring)
        } finally {
            if (morph.value > 0.02f) settle(false)
        }
    }

    BackHandler(enabled = settingsRoute != null && !morphStarted) { settingsRoute = null }
    BackHandler(enabled = detail != null && !morphStarted) { detail = null }
    BackHandler(enabled = showSearch && !morphStarted) { showSearch = false }

    val playSongs: (List<Song>, Int) -> Unit = { songs, index ->
        if (songs.isNotEmpty()) playerViewModel.play(songs, index)
    }
    val shuffleSongs: (List<Song>) -> Unit = { songs ->
        if (songs.isNotEmpty()) {
            playerViewModel.play(songs.shuffled(), 0)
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
    val onFavorite: (Song) -> Unit = { libraryViewModel.toggleFavorite(it.id) }
    val onPlayNext: (Song) -> Unit = { playerViewModel.playNext(it) }
    val onAddToQueue: (Song) -> Unit = { playerViewModel.addToQueue(listOf(it)) }
    val onAddToPlaylist: (Song) -> Unit = { pickerSong = it }

    val navItems = remember {
        listOf(
            NavItem("Home", EchoIcons.Home),
            NavItem("Radio", EchoIcons.Radio),
            NavItem("Search", EchoIcons.Search),
            NavItem("Library", EchoIcons.Library),
            NavItem("More", EchoIcons.More),
        )
    }
    val selectedNav by remember(sectionIndex, showSearch) {
        derivedStateOf {
            when {
                showSearch -> 2
                Section.entries[sectionIndex] == Section.LIBRARY -> 3
                Section.entries[sectionIndex] == Section.MORE -> 4
                Section.entries[sectionIndex] == Section.EXPLORE -> 1
                else -> 0
            }
        }
    }
    val chromeAlpha by remember { derivedStateOf { (1f - morph.value * 2.6f).coerceIn(0f, 1f) } }
    val searchResults by remember(uiState.query, uiState.songs, uiState.albums, uiState.artists) {
        derivedStateOf { uiState.search(uiState.query) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = sectionIndex,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 24 }) togetherWith
                    fadeOut(tween(140))
            },
            label = "section",
        ) { index ->
            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                when (Section.entries[index]) {
                    Section.HOME -> HomeScreen(
                        state = uiState,
                        onSongClick = playSongs,
                        onShuffleAll = { shuffleSongs(uiState.songs) },
                        onPlayPlaylist = { playlist ->
                            if (playlist.isSmart) {
                                shuffleSongs(uiState.songsFor(playlist))
                            } else {
                                openPlaylist(playlist)
                            }
                        },
                        onOpenLibrary = { sectionIndex = Section.LIBRARY.ordinal },
                        onHistoryClick = { sectionIndex = Section.LIBRARY.ordinal },
                        onSettingsClick = { sectionIndex = Section.MORE.ordinal },
                        onFavorite = onFavorite,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist,
                    )
                    Section.EXPLORE -> ExploreScreen(
                        state = uiState,
                        onPlayStation = { songs, title ->
                            shuffleSongs(songs)
                            Toast.makeText(context, "Playing $title", Toast.LENGTH_SHORT).show()
                        },
                        onArtistClick = openArtist,
                        onOpenLibrary = { sectionIndex = Section.LIBRARY.ordinal },
                    )
                    Section.LIBRARY -> LibraryHubScreen(
                        state = uiState,
                        onSongClick = playSongs,
                        onFavoriteClick = onFavorite,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist,
                        onAlbumClick = openAlbum,
                        onArtistClick = openArtist,
                        onPlaylistClick = openPlaylist,
                        onCreatePlaylist = {
                            createForSong = null
                            showCreatePlaylist = true
                        },
                        onSearchClick = { showSearch = true },
                        onSortClick = { showSortSheet = true },
                        onSettingsClick = { sectionIndex = Section.MORE.ordinal },
                        onRefresh = libraryViewModel::refresh,
                    )
                    Section.MORE -> MoreScreen(
                        settings = settings,
                        library = uiState,
                        onThemeStyle = onThemeStyle,
                        onDynamicNowPlaying = onDynamicNowPlaying,
                        onPlayPauseShape = onPlayPauseShape,
                        onAnimationSpeed = onAnimationSpeed,
                        onLyricsAlignment = onLyricsAlignment,
                        onLyricsFontScale = onLyricsFontScale,
                        onOpenEqualizer = { settingsRoute = SettingsRoute.Equalizer },
                        onOpenIcons = { settingsRoute = SettingsRoute.Icons },
                        onRefreshLibrary = libraryViewModel::refresh,
                    )
                }
            }
        }

        // Two-tier floating dock: mini-player pill above the navigation pill.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 8.dp)
                .graphicsLayer { alpha = chromeAlpha },
        ) {
            if (playerState.hasTrack) {
                MiniPlayer(
                    state = playerState,
                    position = playerViewModel.position,
                    onExpand = { settle(true) },
                    onPlayPause = playerViewModel::togglePlayPause,
                    onNext = playerViewModel::next,
                    onPrevious = playerViewModel::previous,
                    palette = palette,
                    onDragUp = { delta -> dragBy(delta) },
                    onDragFinished = { settle(morph.value > 0.3f) },
                )
            }
            FloatingNavPill(
                items = navItems,
                selected = selectedNav,
                onSelect = { index ->
                    when (index) {
                        2 -> showSearch = true
                        3 -> {
                            showSearch = false
                            sectionIndex = Section.LIBRARY.ordinal
                        }
                        4 -> {
                            showSearch = false
                            sectionIndex = Section.MORE.ordinal
                        }
                        else -> {
                            showSearch = false
                            sectionIndex = if (index == 0) Section.HOME.ordinal else Section.EXPLORE.ordinal
                        }
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = showSearch,
            enter = slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(220)),
            exit = slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(160)),
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(Modifier.statusBarsPadding()) {
                    SearchScreen(
                        query = uiState.query,
                        onQueryChange = libraryViewModel::setQuery,
                        results = searchResults,
                        isFavorite = uiState::isFavorite,
                        isCurrentSong = { it == playerState.currentSongId },
                        onBack = { showSearch = false },
                        onSongClick = playSongs,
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

        AnimatedContent(
            targetState = detail,
            transitionSpec = {
                (slideInHorizontally(tween(320)) { it / 4 } + fadeIn(tween(240))) togetherWith
                    (slideOutHorizontally(tween(240)) { -it / 6 } + fadeOut(tween(180)))
            },
            label = "detail",
        ) { route ->
            if (route == null) {
                Box(Modifier.fillMaxSize())
            } else {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
            visible = settingsRoute != null,
            enter = slideInVertically(tween(320)) { it / 8 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(220)) { it / 10 } + fadeOut(tween(150)),
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                when (settingsRoute) {
                    SettingsRoute.Icons -> AppIconScreen(
                        settings = settings,
                        onBack = { settingsRoute = null },
                        onIconSelected = onAppIcon,
                    )
                    SettingsRoute.Equalizer -> EqualizerScreen(
                        settings = settings,
                        onBack = { settingsRoute = null },
                        onEnabledChange = onEqEnabled,
                        onPresetSelected = onEqPreset,
                        onKnobsSaved = onEqKnobs,
                    )
                    null -> Box(Modifier.fillMaxSize())
                }
            }
        }

        NowPlayingHost(
            progress = morph.value,
            state = playerState,
            song = currentSong,
            lyrics = lyrics,
            lyricsLoading = lyricsLoading,
            isFavorite = isFavorite,
            palette = if (settings.dynamicNowPlaying) {
                palette
            } else {
                fallbackTonalColors(darkTheme)
            },
            position = playerViewModel.position,
            audioInfo = audioInfo,
            onCollapse = { settle(false) },
            onPlayPause = playerViewModel::togglePlayPause,
            onNext = playerViewModel::next,
            onPrevious = playerViewModel::previous,
            onSeek = playerViewModel::seekToFraction,
            onShuffle = playerViewModel::toggleShuffle,
            onRepeat = playerViewModel::cycleRepeat,
            onToggleFavorite = playerViewModel::toggleFavorite,
            onOpenQueue = { showQueue = true },
            onSleepTimer = { minutes ->
                playerViewModel.setSleepTimer(minutes)
                val message = when (minutes) {
                    -1 -> "Pausing at the end of this track"
                    0 -> "Sleep timer off"
                    else -> "Sleeping in $minutes minutes"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            },
            onSeekToLyric = playerViewModel::seekTo,
            onAddToPlaylist = { currentSong?.let { pickerSong = it } },
            onSpeedChange = { speed, pitch -> playerViewModel.setPlaybackParameters(speed, pitch) },
            onVolumeChange = playerViewModel::setVolume,
            playPauseShape = settings.playPauseShape,
            animationSpeed = settings.animationSpeed,
            lyricsAlignment = settings.lyricsAlignment,
            lyricsFontScale = settings.lyricsFontScale,
            onDragCollapse = { delta -> dragBy(delta) },
            onDragCollapseFinished = { settle(morph.value > 0.9f) },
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
    if (showQueue) {
        QueueSheet(
            queue = playerState.queue,
            currentIndex = playerState.currentIndex,
            isFavorite = isFavorite,
            shuffle = playerState.shuffle,
            repeatMode = playerState.repeatMode,
            onToggleFavorite = playerViewModel::toggleFavorite,
            onShuffle = playerViewModel::toggleShuffle,
            onRepeat = playerViewModel::cycleRepeat,
            onRadio = {
                shuffleSongs(uiState.songs)
                showQueue = false
            },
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
