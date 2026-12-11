package dev.freecode.sonora.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PlaylistDao {

    @Query(
        "SELECT p.id, p.name, p.createdAt, " +
            "(SELECT COUNT(*) FROM playlist_tracks t WHERE t.playlistId = p.id) AS trackCount " +
            "FROM playlists p ORDER BY p.createdAt ASC",
    )
    abstract fun observePlaylists(): Flow<List<PlaylistWithCount>>

    @Query(
        "SELECT p.id, p.name, p.createdAt, " +
            "(SELECT COUNT(*) FROM playlist_tracks t WHERE t.playlistId = p.id) AS trackCount " +
            "FROM playlists p WHERE p.id = :id",
    )
    abstract fun observePlaylist(id: Long): Flow<PlaylistWithCount?>

    @Insert
    abstract suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    abstract suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    abstract suspend fun clearTracks(playlistId: Long)

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position ASC")
    abstract suspend fun tracks(playlistId: Long): List<PlaylistTrackEntity>

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position ASC")
    abstract fun observeTracks(playlistId: Long): Flow<List<PlaylistTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertTrack(track: PlaylistTrackEntity)

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_tracks WHERE playlistId = :playlistId")
    abstract suspend fun nextPosition(playlistId: Long): Int

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND songId = :songId")
    abstract suspend fun deleteTrack(playlistId: Long, songId: Long)

    @Query("UPDATE playlist_tracks SET position = :position WHERE playlistId = :playlistId AND songId = :songId")
    abstract suspend fun updatePosition(playlistId: Long, songId: Long, position: Int)

    @Transaction
    open suspend fun addSong(playlistId: Long, songId: Long) {
        if (tracks(playlistId).any { it.songId == songId }) return
        upsertTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                songId = songId,
                position = nextPosition(playlistId),
            ),
        )
    }

    @Transaction
    open suspend fun removeSong(playlistId: Long, songId: Long) {
        deleteTrack(playlistId, songId)
        tracks(playlistId).forEachIndexed { index, track ->
            if (track.position != index) updatePosition(playlistId, track.songId, index)
        }
    }

    @Transaction
    open suspend fun reorder(playlistId: Long, from: Int, to: Int) {
        val current = tracks(playlistId).toMutableList()
        if (from !in current.indices || to !in current.indices) return
        val moved = current.removeAt(from)
        current.add(to, moved)
        current.forEachIndexed { index, track ->
            if (track.position != index) updatePosition(playlistId, track.songId, index)
        }
    }
}
