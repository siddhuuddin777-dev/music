package com.siddhu.music.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siddhu.music.data.model.LibrarySnapshot
import com.siddhu.music.data.model.Track
import com.siddhu.music.data.repository.LocalMusicRepository
import com.siddhu.music.player.PlaybackController
import com.siddhu.music.player.PlaybackUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel @Inject constructor(
    private val localMusicRepository: LocalMusicRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _hasAudioPermission = MutableStateFlow(false)
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _isLoadingLibrary = MutableStateFlow(false)
    val isLoadingLibrary: StateFlow<Boolean> = _isLoadingLibrary.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state

    val library: StateFlow<LibrarySnapshot> = _hasAudioPermission
        .flatMapLatest { granted ->
            if (!granted) {
                _isLoadingLibrary.value = false
                flowOf(LibrarySnapshot())
            } else {
                _isLoadingLibrary.value = true
                localMusicRepository.observeLibrary()
                    .onEach { _isLoadingLibrary.value = false }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LibrarySnapshot(),
        )

    val searchResults: StateFlow<List<Track>> = combine(library, _searchQuery) { snapshot, rawQuery ->
        val query = rawQuery.trim()
        if (query.isEmpty()) {
            emptyList()
        } else {
            snapshot.tracks.filter { track ->
                track.title.contains(query, ignoreCase = true) ||
                    track.artist.contains(query, ignoreCase = true) ||
                    track.album.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    fun onPermissionUpdated(granted: Boolean) {
        _hasAudioPermission.value = granted
    }

    fun onFirstFrameRendered() {
        playbackController.connectIfNeeded()
    }

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun playQueue(tracks: List<Track>, startIndex: Int) {
        playbackController.playQueue(tracks, startIndex)
    }

    fun shuffleAll() {
        val allTracks = library.value.tracks
        if (allTracks.isEmpty()) return
        val shuffled = allTracks.shuffled()
        playbackController.playQueue(shuffled, 0)
    }

    fun togglePlayPause() {
        playbackController.togglePlayPause()
    }

    fun skipNext() {
        playbackController.skipNext()
    }

    fun skipPrevious() {
        playbackController.skipPrevious()
    }
}
