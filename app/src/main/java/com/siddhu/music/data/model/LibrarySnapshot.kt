package com.siddhu.music.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class AlbumGroup(
    val id: Long,
    val title: String,
    val artist: String,
    val trackCount: Int,
    val artwork: TrackArtwork,
    val tracks: List<Track>,
)

@Immutable
data class ArtistGroup(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
    val artwork: TrackArtwork,
    val tracks: List<Track>,
)

@Immutable
data class LibrarySnapshot(
    val tracks: List<Track> = emptyList(),
    val recentlyAdded: List<Track> = emptyList(),
    val albums: List<AlbumGroup> = emptyList(),
    val artists: List<ArtistGroup> = emptyList(),
)
