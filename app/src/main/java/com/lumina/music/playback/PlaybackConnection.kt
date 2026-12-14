package com.lumina.music.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.qualifiers.ApplicationContext
import com.lumina.music.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide bridge to [PlaybackService]. Lazily connects a MediaController, mirrors the
 * player into a StateFlow for Compose, and forwards UI commands.
 */
@Singleton
class PlaybackConnection @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PlayerUiState())

    /**
     * Playback head, published on its own flow at 8 Hz. Screens never collect this; only
     * leaf progress composables do, so one tick repaints a 4 dp thumb instead of the screen.
     */
    private val _position = MutableStateFlow(0L)
    val position: StateFlow<Long> = _position.asStateFlow()
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var connection: ListenableFuture<MediaController>? = null
    private var pendingAction: ((MediaController) -> Unit)? = null
    private var ticker: Job? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = publish()
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = publish()
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            publish()
            if (isPlaying) startTicker() else stopTicker()
        }
    }

    init {
        connect()
    }

    private fun connect() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        connection = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mediaController ->
                    controller = mediaController
                    mediaController.addListener(listener)
                    publish()
                    pendingAction?.let { action ->
                        pendingAction = null
                        action(mediaController)
                    }
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun publish() {
        val c = controller ?: return
        val item = c.currentMediaItem
        val metadata = item?.mediaMetadata
        val queue = (0 until c.mediaItemCount).map { index ->
            val mediaItem = c.getMediaItemAt(index)
            val meta = mediaItem.mediaMetadata
            QueueItem(
                mediaId = mediaItem.mediaId.toLongOrNull() ?: 0L,
                title = meta.title?.toString().orEmpty(),
                artist = meta.artist?.toString().orEmpty(),
                artworkUri = meta.artworkUri,
                durationMs = (meta.durationMs ?: 0L).coerceAtLeast(0L),
            )
        }
        val duration = when {
            c.duration != C.TIME_UNSET && c.duration > 0 -> c.duration
            else -> metadata?.durationMs ?: 0L
        }
        _state.value = PlayerUiState(
            isConnected = true,
            currentSongId = item?.mediaId?.toLongOrNull(),
            title = metadata?.title?.toString().orEmpty(),
            artist = metadata?.artist?.toString().orEmpty(),
            album = metadata?.albumTitle?.toString().orEmpty(),
            artworkUri = metadata?.artworkUri,
            isPlaying = c.isPlaying,
            isBuffering = c.playbackState == Player.STATE_BUFFERING,
            positionMs = c.currentPosition.coerceAtLeast(0L),
            durationMs = duration,
            shuffle = c.shuffleModeEnabled,
            repeatMode = c.repeatMode,
            queue = queue,
            currentIndex = c.currentMediaItemIndex,
            sleepTimerEndsAt = _state.value.sleepTimerEndsAt,
            volume = c.volume.coerceIn(0f, 1f),
            speed = c.playbackParameters.speed,
            pitch = c.playbackParameters.pitch,
        )
        _position.value = c.currentPosition.coerceAtLeast(0L)
        if (c.isPlaying) startTicker() else stopTicker()
    }

    private fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = scope.launch {
            while (isActive) {
                val c = controller ?: break
                if (!c.isPlaying) break
                _position.value = c.currentPosition.coerceAtLeast(0L)
                delay(125L)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private fun withController(action: (MediaController) -> Unit) {
        val c = controller
        if (c == null) {
            pendingAction = action
            return
        }
        action(c)
    }

    fun play(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isEmpty()) return
        val items = songs.map { it.toMediaItem() }
        val index = startIndex.coerceIn(0, items.lastIndex)
        withController { c ->
            c.setMediaItems(items, index, 0L)
            c.prepare()
            c.play()
        }
    }

    fun playSong(song: Song) = play(listOf(song))

    fun togglePlayPause() = withController { c ->
        when {
            c.isPlaying -> c.pause()
            c.playbackState == Player.STATE_IDLE -> {
                c.prepare()
                c.play()
            }
            else -> c.play()
        }
    }

    fun next() = withController { it.seekToNextMediaItem() }

    fun previous() = withController {
        if (it.currentPosition > RESTART_THRESHOLD_MS) it.seekTo(0L) else it.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) = withController {
        val target = positionMs.coerceIn(0L, _state.value.durationMs.takeIf { d -> d > 0 } ?: positionMs)
        it.seekTo(target)
        _position.value = target
    }

    fun seekToFraction(fraction: Float) {
        val duration = _state.value.durationMs
        if (duration > 0L) seekTo((duration * fraction.coerceIn(0f, 1f)).toLong())
    }

    fun setPlaybackParameters(speed: Float, pitch: Float) = withController { c ->
        val s = speed.coerceIn(0.25f, 4f)
        val p = pitch.coerceIn(0.25f, 4f)
        c.playbackParameters = PlaybackParameters(s, p)
        _state.update { it.copy(speed = s, pitch = p) }
    }

    fun setVolume(volume: Float) = withController { c ->
        c.volume = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = c.volume) }
    }

    fun toggleShuffle() = withController { c ->
        c.shuffleModeEnabled = !c.shuffleModeEnabled
        publish()
    }

    fun cycleRepeat() = withController { c ->
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        publish()
    }

    fun setRepeatMode(mode: Int) = withController { c ->
        c.repeatMode = mode
        publish()
    }

    fun playQueueItem(index: Int) = withController { c ->
        if (index in 0 until c.mediaItemCount) {
            c.seekToDefaultPosition(index)
            c.play()
        }
    }

    fun moveQueueItem(from: Int, to: Int) = withController { c ->
        if (from in 0 until c.mediaItemCount && to in 0 until c.mediaItemCount) {
            c.moveMediaItem(from, to)
            publish()
        }
    }

    fun removeQueueItem(index: Int) = withController { c ->
        if (index in 0 until c.mediaItemCount) {
            c.removeMediaItem(index)
            publish()
        }
    }

    fun addToQueue(songs: List<Song>) = withController { c ->
        c.addMediaItems(songs.map { it.toMediaItem() })
        publish()
    }

    fun playNext(song: Song) = withController { c ->
        val index = (c.currentMediaItemIndex + 1).coerceIn(0, c.mediaItemCount)
        c.addMediaItem(index, song.toMediaItem())
        publish()
    }

    fun setSleepTimer(minutes: Int) = withController { c ->
        c.sendCustomCommand(
            SessionCommand(PlaybackService.CMD_SLEEP_TIMER, Bundle.EMPTY),
            Bundle().apply { putInt(PlaybackService.ARG_SLEEP_MINUTES, minutes) },
        )
        _state.update {
            it.copy(
                sleepTimerEndsAt = if (minutes > 0) {
                    System.currentTimeMillis() + minutes * 60_000L
                } else {
                    null
                },
            )
        }
    }

    fun release() {
        stopTicker()
        connection?.let { MediaController.releaseFuture(it) }
        connection = null
        controller = null
    }

    private companion object {
        const val RESTART_THRESHOLD_MS = 3_000L
    }
}
