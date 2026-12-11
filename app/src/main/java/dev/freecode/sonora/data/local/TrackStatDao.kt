package dev.freecode.sonora.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TrackStatDao {

    @Query("SELECT * FROM track_stats")
    abstract fun observeAll(): Flow<List<TrackStatEntity>>

    @Query("SELECT * FROM track_stats WHERE songId = :songId")
    abstract suspend fun get(songId: Long): TrackStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(stat: TrackStatEntity)

    @Transaction
    open suspend fun recordPlay(songId: Long) {
        val existing = get(songId)
        upsert(
            existing?.copy(
                playCount = existing.playCount + 1,
                lastPlayedAt = System.currentTimeMillis(),
            ) ?: TrackStatEntity(
                songId = songId,
                playCount = 1,
                lastPlayedAt = System.currentTimeMillis(),
            ),
        )
    }

    @Transaction
    open suspend fun setFavorite(songId: Long, favorite: Boolean) {
        val existing = get(songId) ?: TrackStatEntity(songId = songId)
        upsert(existing.copy(favorite = favorite))
    }
}
