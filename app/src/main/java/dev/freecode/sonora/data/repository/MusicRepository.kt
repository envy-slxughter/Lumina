package dev.freecode.sonora.data.repository

import dev.freecode.sonora.data.model.LibrarySort
import dev.freecode.sonora.data.model.MusicLibrary
import dev.freecode.sonora.data.model.Song
import kotlinx.coroutines.flow.StateFlow

data class TrackStat(
    val playCount: Int = 0,
    val favorite: Boolean = false,
    val lastPlayedAt: Long = 0L,
)

interface MusicRepository {
    val library: StateFlow<MusicLibrary>
    val stats: StateFlow<Map<Long, TrackStat>>

    suspend fun refresh(): Result<Unit>
    fun song(id: Long): Song?
    fun songsSorted(sort: LibrarySort): List<Song>
    fun favoriteSongs(): List<Song>
    fun recentlyAddedSongs(limit: Int = 100): List<Song>
    fun mostPlayedSongs(limit: Int = 100): List<Song>
    suspend fun setFavorite(songId: Long, favorite: Boolean)
    suspend fun recordPlay(songId: Long)
}
