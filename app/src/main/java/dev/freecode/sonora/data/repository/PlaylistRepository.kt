package dev.freecode.sonora.data.repository

import dev.freecode.sonora.data.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<Playlist>>
    fun observePlaylistSongIds(playlistId: Long): Flow<List<Long>>
    suspend fun createPlaylist(name: String): Long
    suspend fun renamePlaylist(id: Long, name: String)
    suspend fun deletePlaylist(id: Long)
    suspend fun addSong(playlistId: Long, songId: Long)
    suspend fun removeSong(playlistId: Long, songId: Long)
    suspend fun reorder(playlistId: Long, from: Int, to: Int)
}
