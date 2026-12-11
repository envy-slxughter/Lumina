package dev.freecode.sonora.data.model

import android.net.Uri

/** A single audio track discovered through MediaStore. */
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val artistId: Long,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val year: Int,
    val dateAdded: Long,
    val path: String,
    val contentUri: Uri,
    val albumArtUri: Uri?,
) {
    val displayAlbum: String get() = album.ifBlank { "Unknown album" }
    val displayArtist: String get() = artist.ifBlank { "Unknown artist" }
}

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val year: Int,
    val songCount: Int,
    val artUri: Uri?,
    val songs: List<Song> = emptyList(),
) {
    val durationMs: Long get() = songs.sumOf { it.durationMs }
}

data class Artist(
    val id: Long,
    val name: String,
    val albumCount: Int,
    val songCount: Int,
    val artUri: Uri?,
    val songs: List<Song> = emptyList(),
)

enum class PlaylistKind { USER, FAVORITES, RECENT, MOST_PLAYED }

data class Playlist(
    val id: Long,
    val name: String,
    val kind: PlaylistKind,
    val trackCount: Int,
) {
    val isSmart: Boolean get() = kind != PlaylistKind.USER
}

/** Result of one MediaStore scan, already grouped for the UI. */
data class MusicLibrary(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val scannedAt: Long = 0L,
) {
    val isEmpty: Boolean get() = songs.isEmpty()
}

enum class LibrarySort(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    DATE_ADDED("Date added"),
    DURATION("Duration"),
}

enum class RepeatMode { OFF, ALL, ONE }

/** Media ids for the three built-in smart playlists, kept negative so they never collide with Room rows. */
object SmartPlaylists {
    const val FAVORITES_ID = -1L
    const val RECENT_ID = -2L
    const val MOST_PLAYED_ID = -3L
}
