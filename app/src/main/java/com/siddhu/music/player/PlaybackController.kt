package com.siddhu.music.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.siddhu.music.data.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lightweight singleton bridge between Compose UI and PlaybackService via Media3 MediaController.
 * Connects lazily after first frame so cold launch has zero IPC blocking.
 */
@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRoutingMonitor: AudioRoutingMonitor,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val trackIndex = mutableMapOf<String, Track>()
    private var controller: MediaController? = null
    private var connectJob: Job? = null
    private var positionTickerJob: Job? = null

    init {
        scope.launch {
            audioRoutingMonitor.connectedOutputName.collect { outputName ->
                _state.update { it.copy(connectedOutputName = outputName) }
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncFromPlayer(player)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncTicker(isPlaying)
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.message ?: "Unable to play this track",
                )
            }
        }
    }

    fun connectIfNeeded() {
        audioRoutingMonitor.startUiObservation()
        if (controller != null || connectJob?.isActive == true) return
        connectJob = scope.launch {
            try {
                val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
                val mediaController = MediaController.Builder(context, token)
                    .buildAsync()
                    .await()
                mediaController.addListener(playerListener)
                controller = mediaController
                syncFromPlayer(mediaController)
                syncTicker(mediaController.isPlaying)
            } catch (_: Exception) {
                // Service bind may fail momentarily during shutdown; safe to retry on next action.
            }
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        tracks.forEach { trackIndex[it.id.toString()] = it }

        val mediaItems = tracks.map { it.toMediaItem() }
        val selectedTrack = tracks[safeIndex]

        // Immediate optimistic UI feedback on tap
        _state.update {
            it.copy(
                currentTrack = selectedTrack,
                isPlaying = true,
                positionMs = 0L,
                durationMs = selectedTrack.durationMs,
                hasPrevious = safeIndex > 0,
                hasNext = safeIndex < tracks.lastIndex,
                errorMessage = null,
            )
        }

        scope.launch {
            val player = awaitController() ?: return@launch
            player.setMediaItems(mediaItems, safeIndex, 0L)
            player.prepare()
            player.play()
        }
    }

    fun togglePlayPause() {
        scope.launch {
            val player = awaitController() ?: return@launch
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                player.play()
            }
        }
    }

    fun skipNext() {
        scope.launch {
            val player = awaitController() ?: return@launch
            if (player.hasNextMediaItem()) {
                player.seekToNextMediaItem()
                player.play()
            }
        }
    }

    fun skipPrevious() {
        scope.launch {
            val player = awaitController() ?: return@launch
            if (player.currentPosition > 3_000L) {
                player.seekTo(0L)
            } else if (player.hasPreviousMediaItem()) {
                player.seekToPreviousMediaItem()
                player.play()
            } else {
                player.seekTo(0L)
            }
        }
    }

    fun toggleShuffle() {
        scope.launch {
            val player = awaitController() ?: return@launch
            player.shuffleModeEnabled = !player.shuffleModeEnabled
        }
    }

    fun seekTo(positionMs: Long) {
        scope.launch {
            val player = awaitController() ?: return@launch
            val clamped = positionMs.coerceIn(0L, player.duration.coerceAtLeast(0L))
            player.seekTo(clamped)
            _state.update { it.copy(positionMs = clamped) }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private suspend fun awaitController(): MediaController? {
        controller?.let { return it }
        connectIfNeeded()
        connectJob?.join()
        return controller
    }

    private fun syncFromPlayer(player: Player) {
        val currentId = player.currentMediaItem?.mediaId
        val mappedTrack = currentId?.let { trackIndex[it] }
        val duration = player.duration.takeIf { it > 0L } ?: mappedTrack?.durationMs ?: 0L
        _state.update {
            it.copy(
                currentTrack = mappedTrack ?: it.currentTrack?.takeIf { t -> t.id.toString() == currentId },
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = duration,
                hasPrevious = player.hasPreviousMediaItem(),
                hasNext = player.hasNextMediaItem(),
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = player.repeatMode,
            )
        }
    }

    private fun syncTicker(isPlaying: Boolean) {
        positionTickerJob?.cancel()
        if (!isPlaying) return
        positionTickerJob = scope.launch {
            while (isActive) {
                val player = controller ?: break
                if (!player.isPlaying) break
                val duration = player.duration.takeIf { it > 0L } ?: _state.value.durationMs
                _state.update {
                    it.copy(
                        positionMs = player.currentPosition.coerceAtLeast(0L),
                        durationMs = duration,
                    )
                }
                delay(250L)
            }
        }
    }

    private fun Track.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artwork.albumArtUri)
            .build()

        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
    }
}
