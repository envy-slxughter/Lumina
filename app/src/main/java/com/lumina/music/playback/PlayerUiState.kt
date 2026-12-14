package com.lumina.music.playback

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.lumina.music.data.model.Song

fun Song.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id.toString())
    .setUri(contentUri)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(displayArtist)
            .setAlbumTitle(displayAlbum)
            .setArtworkUri(albumArtUri)
            .setDurationMs(durationMs)
            .setIsBrowsable(false)
            .setIsPlayable(true)
            .build(),
    )
    .build()

data class QueueItem(
    val mediaId: Long,
    val title: String,
    val artist: String,
    val artworkUri: Uri?,
    val durationMs: Long,
)

data class PlayerUiState(
    val isConnected: Boolean = false,
    val currentSongId: Long? = null,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val artworkUri: Uri? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val queue: List<QueueItem> = emptyList(),
    val currentIndex: Int = -1,
    val sleepTimerEndsAt: Long? = null,
    val volume: Float = 1f,
    val speed: Float = 1f,
    val pitch: Float = 1f,
) {
    val hasTrack: Boolean get() = currentSongId != null
}
