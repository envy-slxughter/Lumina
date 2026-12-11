package dev.freecode.sonora.data.repository

import dev.freecode.sonora.data.local.PlaylistDao
import dev.freecode.sonora.data.local.PlaylistEntity
import dev.freecode.sonora.data.model.Playlist
import dev.freecode.sonora.data.model.PlaylistKind
import dev.freecode.sonora.data.model.SmartPlaylists
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val musicRepository: MusicRepository,
) : PlaylistRepository {

    override fun observePlaylists(): Flow<List<Playlist>> = combine(
        playlistDao.observePlaylists(),
        musicRepository.library,
        musicRepository.stats,
    ) { userPlaylists, library, stats ->
        val smart = listOf(
            Playlist(
                id = SmartPlaylists.FAVORITES_ID,
                name = "Favorites",
                kind = PlaylistKind.FAVORITES,
                trackCount = stats.values.count { it.favorite },
            ),
            Playlist(
                id = SmartPlaylists.RECENT_ID,
                name = "Recently added",
                kind = PlaylistKind.RECENT,
                trackCount = library.songs.size,
            ),
            Playlist(
                id = SmartPlaylists.MOST_PLAYED_ID,
                name = "Most played",
                kind = PlaylistKind.MOST_PLAYED,
                trackCount = stats.values.count { it.playCount > 0 },
            ),
        )
        smart + userPlaylists.map {
            Playlist(
                id = it.id,
                name = it.name,
                kind = PlaylistKind.USER,
                trackCount = it.trackCount,
            )
        }
    }

    override fun observePlaylistSongIds(playlistId: Long): Flow<List<Long>> =
        if (playlistId < 0) emptyFlow() else playlistDao.observeTracks(playlistId).map { tracks ->
            tracks.sortedBy { it.position }.map { it.songId }
        }

    override suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(PlaylistEntity(name = name.trim().ifBlank { "New playlist" }))

    override suspend fun renamePlaylist(id: Long, name: String) {
        playlistDao.rename(id, name.trim().ifBlank { "Playlist" })
    }

    override suspend fun deletePlaylist(id: Long) {
        playlistDao.clearTracks(id)
        playlistDao.delete(id)
    }

    override suspend fun addSong(playlistId: Long, songId: Long) {
        if (playlistId >= 0) playlistDao.addSong(playlistId, songId)
    }

    override suspend fun removeSong(playlistId: Long, songId: Long) {
        if (playlistId >= 0) playlistDao.removeSong(playlistId, songId)
    }

    override suspend fun reorder(playlistId: Long, from: Int, to: Int) {
        if (playlistId >= 0) playlistDao.reorder(playlistId, from, to)
    }
}
