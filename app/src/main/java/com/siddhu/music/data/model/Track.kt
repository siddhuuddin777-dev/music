package com.siddhu.music.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable

@Immutable
data class TrackArtwork(
    val trackUri: Uri,
    val albumArtUri: Uri?,
)

@Immutable
data class Track(
    val id: Long,
    val uri: Uri,
    val artwork: TrackArtwork,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val dateAddedSec: Long,
    val mimeType: String,
    val sizeBytes: Long,
)
