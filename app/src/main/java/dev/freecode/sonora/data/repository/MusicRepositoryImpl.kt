package dev.freecode.sonora.data.repository

import dev.freecode.sonora.data.local.TrackStatDao
import dev.freecode.sonora.data.mediastore.MediaStoreDataSource
import dev.freecode.sonora.data.model.Album
import dev.freecode.sonora.data.model.Artist
import dev.freecode.sonora.data.model.LibrarySort
import dev.freecode.sonora.data.model.MusicLibrary
import dev.freecode.sonora.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val mediaStore: MediaStoreDataSource,
    private val trackStatDao: TrackStatDao,
) : MusicRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()

    private val _library = MutableStateFlow(MusicLibrary())
    override val library: StateFlow<MusicLibrary> = _library.asStateFlow()

    override val stats: StateFlow<Map<Long, TrackStat>> = trackStatDao.observeAll()
        .map { rows -> rows.associate { it.songId to TrackStat(it.playCount, it.favorite, it.lastPlayedAt) } }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    override suspend fun refresh(): Result<Unit> = refreshMutex.withLock {
        runCatching {
            val songs = mediaStore.querySongs()
            _library.value = buildLibrary(songs)
        }
    }

    override fun song(id: Long): Song? = _library.value.songs.firstOrNull { it.id == id }

    override fun songsSorted(sort: LibrarySort): List<Song> {
        val songs = _library.value.songs
        return when (sort) {
            LibrarySort.TITLE -> songs.sortedWith(compareBy<Song> { it.title.lowercase() })
            LibrarySort.ARTIST -> songs.sortedWith(
                compareBy<Song> { it.displayArtist.lowercase() }
                    .thenBy { it.displayAlbum.lowercase() }
                    .thenBy { it.trackNumber },
            )
            LibrarySort.ALBUM -> songs.sortedWith(
                compareBy<Song> { it.displayAlbum.lowercase() }
                    .thenBy { it.trackNumber },
            )
            LibrarySort.DATE_ADDED -> songs.sortedByDescending { it.dateAdded }
            LibrarySort.DURATION -> songs.sortedBy { it.durationMs }
        }
    }

    override fun favoriteSongs(): List<Song> {
        val favorites = stats.value.filterValues { it.favorite }.keys
        return _library.value.songs
            .filter { it.id in favorites }
            .sortedWith(compareBy<Song> { it.title.lowercase() })
    }

    override fun recentlyAddedSongs(limit: Int): List<Song> =
        _library.value.songs.sortedByDescending { it.dateAdded }.take(limit)

    override fun mostPlayedSongs(limit: Int): List<Song> {
        val plays = stats.value
        return _library.value.songs
            .filter { (plays[it.id]?.playCount ?: 0) > 0 }
            .sortedWith(
                compareByDescending<Song> { plays[it.id]?.playCount ?: 0 }
                    .thenBy { it.title.lowercase() },
            )
            .take(limit)
    }

    override suspend fun setFavorite(songId: Long, favorite: Boolean) {
        trackStatDao.setFavorite(songId, favorite)
    }

    override suspend fun recordPlay(songId: Long) {
        trackStatDao.recordPlay(songId)
    }

    private fun buildLibrary(songs: List<Song>): MusicLibrary {
        val albums = songs.groupBy { it.albumId }
            .map { (albumId, tracks) ->
                val ordered = tracks.sortedBy { it.trackNumber }
                val first = ordered.first()
                Album(
                    id = albumId,
                    title = first.displayAlbum,
                    artist = ordered.groupingBy { it.displayArtist }.eachCount()
                        .maxByOrNull { it.value }?.key.orEmpty(),
                    year = ordered.maxOfOrNull { it.year } ?: 0,
                    songCount = ordered.size,
                    artUri = ordered.firstNotNullOfOrNull { it.albumArtUri },
                    songs = ordered,
                )
            }
            .sortedWith(compareBy<Album> { it.title.lowercase() })

        val artists = songs.groupBy { it.artistId }
            .map { (artistId, tracks) ->
                val first = tracks.first()
                Artist(
                    id = artistId,
                    name = first.displayArtist,
                    albumCount = tracks.map { it.albumId }.distinct().size,
                    songCount = tracks.size,
                    artUri = tracks.firstNotNullOfOrNull { it.albumArtUri },
                    songs = tracks.sortedWith(compareBy<Song> { it.title.lowercase() }),
                )
            }
            .sortedWith(compareBy<Artist> { it.name.lowercase() })

        return MusicLibrary(
            songs = songs,
            albums = albums,
            artists = artists,
            scannedAt = System.currentTimeMillis(),
        )
    }
}
