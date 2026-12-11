package dev.freecode.sonora.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.freecode.sonora.data.model.Album
import dev.freecode.sonora.data.model.Artist
import dev.freecode.sonora.data.model.LibrarySort
import dev.freecode.sonora.data.model.MusicLibrary
import dev.freecode.sonora.data.model.Playlist
import dev.freecode.sonora.data.model.PlaylistKind
import dev.freecode.sonora.data.model.Song
import dev.freecode.sonora.data.repository.MusicRepository
import dev.freecode.sonora.data.repository.PlaylistRepository
import dev.freecode.sonora.data.repository.TrackStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchResults(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
) {
    val isEmpty: Boolean get() = songs.isEmpty() && albums.isEmpty() && artists.isEmpty()
    val total: Int get() = songs.size + albums.size + artists.size
}

data class LibraryUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val stats: Map<Long, TrackStat> = emptyMap(),
    val sort: LibrarySort = LibrarySort.TITLE,
    val query: String = "",
    val error: String? = null,
) {
    val libraryIsEmpty: Boolean get() = songs.isEmpty()

    val favorites: List<Song>
        get() = songs.filter { stats[it.id]?.favorite == true }

    val recentlyAdded: List<Song>
        get() = songs.sortedByDescending { it.dateAdded }.take(100)

    val mostPlayed: List<Song>
        get() = songs
            .filter { (stats[it.id]?.playCount ?: 0) > 0 }
            .sortedByDescending { stats[it.id]?.playCount ?: 0 }
            .take(100)

    fun isFavorite(songId: Long): Boolean = stats[songId]?.favorite == true

    fun playCount(songId: Long): Int = stats[songId]?.playCount ?: 0

    fun songsFor(playlist: Playlist): List<Song> = when (playlist.kind) {
        PlaylistKind.FAVORITES -> favorites
        PlaylistKind.RECENT -> recentlyAdded
        PlaylistKind.MOST_PLAYED -> mostPlayed
        PlaylistKind.USER -> emptyList()
    }

    fun search(query: String): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SearchResults()
        val matches = { value: String -> value.contains(trimmed, ignoreCase = true) }
        return SearchResults(
            songs = songs.filter { matches(it.title) || matches(it.displayArtist) || matches(it.displayAlbum) },
            albums = albums.filter { matches(it.title) || matches(it.artist) },
            artists = artists.filter { matches(it.name) },
        )
    }
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                musicRepository.library,
                musicRepository.stats,
                playlistRepository.observePlaylists(),
            ) { library, stats, playlists ->
                Triple(library, stats, playlists)
            }.collect { (library, stats, playlists) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = state.isLoading && library.scannedAt == 0L,
                        songs = sortSongs(library, stats, state.sort),
                        albums = library.albums,
                        artists = library.artists,
                        playlists = playlists,
                        stats = stats,
                    )
                }
            }
        }
        viewModelScope.launch {
            musicRepository.refresh()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            musicRepository.refresh().onFailure { error ->
                _uiState.update { it.copy(error = error.message ?: "Could not read the media library") }
            }
            _uiState.update { it.copy(isRefreshing = false, isLoading = false) }
        }
    }

    fun setSort(sort: LibrarySort) {
        _uiState.update { state ->
            val library = MusicLibrary(state.songs, state.albums, state.artists)
            state.copy(sort = sort, songs = sortSongs(library, state.stats, sort))
        }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            musicRepository.setFavorite(songId, !_uiState.value.isFavorite(songId))
        }
    }

    fun createPlaylist(name: String, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            onCreated(playlistRepository.createPlaylist(name))
        }
    }

    fun renamePlaylist(id: Long, name: String) {
        viewModelScope.launch { playlistRepository.renamePlaylist(id, name) }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch { playlistRepository.deletePlaylist(id) }
    }

    fun addToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { playlistRepository.addSong(playlistId, songId) }
    }

    fun removeFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { playlistRepository.removeSong(playlistId, songId) }
    }

    fun reorderPlaylist(playlistId: Long, from: Int, to: Int) {
        viewModelScope.launch { playlistRepository.reorder(playlistId, from, to) }
    }

    fun playlistSongs(playlistId: Long): Flow<List<Song>> =
        playlistRepository.observePlaylistSongIds(playlistId).map { ids ->
            ids.mapNotNull { musicRepository.song(it) }
        }

    private fun sortSongs(
        library: MusicLibrary,
        stats: Map<Long, TrackStat>,
        sort: LibrarySort,
    ): List<Song> {
        val songs = library.songs
        return when (sort) {
            LibrarySort.TITLE -> songs.sortedWith(compareBy<Song> { it.title.lowercase() })
            LibrarySort.ARTIST -> songs.sortedWith(
                compareBy<Song> { it.displayArtist.lowercase() }
                    .thenBy { it.displayAlbum.lowercase() }
                    .thenBy { it.trackNumber },
            )
            LibrarySort.ALBUM -> songs.sortedWith(
                compareBy<Song> { it.displayAlbum.lowercase() }.thenBy { it.trackNumber },
            )
            LibrarySort.DATE_ADDED -> songs.sortedByDescending { it.dateAdded }
            LibrarySort.DURATION -> songs.sortedBy { it.durationMs }
        }.let { sorted ->
            // Stats are observed separately; sorting by them is not offered, but keeping the
            // parameter documents that the list intentionally ignores play counts.
            if (stats.isEmpty()) sorted else sorted
        }
    }
}
