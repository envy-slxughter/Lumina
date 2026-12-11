package dev.freecode.sonora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlaylistEntity::class, PlaylistTrackEntity::class, TrackStatEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SonoraDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun trackStatDao(): TrackStatDao

    companion object {
        const val NAME = "sonora.db"
    }
}
