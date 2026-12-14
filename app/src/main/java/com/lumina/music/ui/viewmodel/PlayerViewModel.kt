package com.lumina.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.lumina.music.data.lyrics.Lyrics
import com.lumina.music.data.lyrics.LyricsRepository
import com.lumina.music.data.model.Song
import com.lumina.music.data.repository.MusicRepository
import com.lumina.music.playback.PlaybackConnection
import com.lumina.music.playback.PlayerUiState
import com.lumina.music.ui.util.AudioInfo
import com.lumina.music.ui.util.AudioInfoReader
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playback: PlaybackConnection,
    private val musicRepository: MusicRepository,
    private val lyricsRepository: LyricsRepository,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    val playerState: StateFlow<PlayerUiState> = playback.state

    /** Leaf-only playback head. Screens must not read this outside a progress composable. */
    val position: StateFlow<Long> = playback.position

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _lyrics = MutableStateFlow<Lyrics>(Lyrics.Empty)
    val lyrics: StateFlow<Lyrics> = _lyrics.asStateFlow()

    private val _lyricsLoading = MutableStateFlow(false)
    val lyricsLoading: StateFlow<Boolean> = _lyricsLoading.asStateFlow()

    private val _audioInfo = MutableStateFlow<AudioInfo?>(null)
    val audioInfo: StateFlow<AudioInfo?> = _audioInfo.asStateFlow()

    val isFavorite: StateFlow<Boolean> = combine(
        playerState.map { it.currentSongId }.distinctUntilChanged(),
        musicRepository.stats,
    ) { songId, stats ->
        songId != null && stats[songId]?.favorite == true
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val currentPlayCount: StateFlow<Int> = combine(
        playerState.map { it.currentSongId }.distinctUntilChanged(),
        musicRepository.stats,
    ) { songId, stats ->
        songId?.let { stats[it]?.playCount } ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch {
            playerState.map { it.currentSongId }.distinctUntilChanged().collect { songId ->
                val song = songId?.let { musicRepository.song(it) }
                _currentSong.value = song
                _lyrics.value = Lyrics.Empty
                _audioInfo.value = song?.let { AudioInfoReader.cached(it.id) }
                if (song != null) {
                    _audioInfo.value = AudioInfoReader.read(appContext, song)
                    _lyricsLoading.value = true
                    _lyrics.value = runCatching { lyricsRepository.lyricsFor(song) }
                        .getOrDefault(Lyrics.Empty)
                    _lyricsLoading.value = false
                }
            }
        }
    }

    fun play(songs: List<Song>, startIndex: Int = 0) {
        playback.play(songs, startIndex)
    }

    fun playSong(song: Song) {
        playback.playSong(song)
    }

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)
    fun seekToFraction(fraction: Float) = playback.seekToFraction(fraction)
    fun toggleShuffle() = playback.toggleShuffle()
    fun cycleRepeat() = playback.cycleRepeat()
    fun playQueueItem(index: Int) = playback.playQueueItem(index)
    fun moveQueueItem(from: Int, to: Int) = playback.moveQueueItem(from, to)
    fun removeQueueItem(index: Int) = playback.removeQueueItem(index)
    fun addToQueue(songs: List<Song>) = playback.addToQueue(songs)
    fun playNext(song: Song) = playback.playNext(song)
    fun setSleepTimer(minutes: Int) = playback.setSleepTimer(minutes)
    fun setVolume(volume: Float) = playback.setVolume(volume)
    fun setPlaybackParameters(speed: Float, pitch: Float) = playback.setPlaybackParameters(speed, pitch)

    fun toggleFavorite() {
        val songId = playerState.value.currentSongId ?: return
        viewModelScope.launch {
            musicRepository.setFavorite(songId, !isFavorite.value)
        }
    }

    fun setFavorite(songId: Long, favorite: Boolean) {
        viewModelScope.launch { musicRepository.setFavorite(songId, favorite) }
    }
}
