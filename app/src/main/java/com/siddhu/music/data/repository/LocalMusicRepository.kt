package com.siddhu.music.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.siddhu.music.data.model.AlbumGroup
import com.siddhu.music.data.model.ArtistGroup
import com.siddhu.music.data.model.LibrarySnapshot
import com.siddhu.music.data.model.Track
import com.siddhu.music.data.model.TrackArtwork
import com.siddhu.music.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalMusicRepository @Inject constructor(
    private val contentResolver: ContentResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val audioCollectionUri: Uri =
        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

    private val albumArtBaseUri: Uri = Uri.parse("content://media/external/audio/albumart")

    fun observeLibrary(): Flow<LibrarySnapshot> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        try {
            contentResolver.registerContentObserver(audioCollectionUri, true, observer)
        } catch (_: SecurityException) {
            // Permission may not yet be granted; ViewModel refreshes once granted.
        }
        trySend(Unit)

        awaitClose {
            try {
                contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
                // Ignore if never registered.
            }
        }
    }.let { triggers ->
        kotlinx.coroutines.flow.flow {
            var latestPending = false
            triggers.collect {
                if (!latestPending) {
                    latestPending = true
                    try {
                        emit(queryLibrarySnapshot())
                    } finally {
                        latestPending = false
                    }
                }
            }
        }
    }.flowOn(ioDispatcher)

    suspend fun queryLibrarySnapshot(): LibrarySnapshot = withContext(ioDispatcher) {
        val tracks = queryAudioTracks()
        if (tracks.isEmpty()) return@withContext LibrarySnapshot()

        val recentlyAdded = tracks
            .sortedByDescending { it.dateAddedSec }
            .take(16)

        val albums = tracks
            .groupBy { it.albumId }
            .values
            .map { group ->
                val lead = group.first()
                AlbumGroup(
                    id = lead.albumId,
                    title = lead.album,
                    artist = lead.artist,
                    trackCount = group.size,
                    artwork = lead.artwork,
                    tracks = group.sortedWith(compareBy({ it.trackNumber }, { it.title.lowercase() })),
                )
            }
            .sortedBy { it.title.lowercase() }

        val artists = tracks
            .groupBy { it.artist }
            .map { (artistName, group) ->
                val lead = group.first()
                ArtistGroup(
                    name = artistName,
                    trackCount = group.size,
                    albumCount = group.map { it.albumId }.distinct().size,
                    artwork = lead.artwork,
                    tracks = group.sortedBy { it.title.lowercase() },
                )
            }
            .sortedBy { it.name.lowercase() }

        LibrarySnapshot(
            tracks = tracks,
            recentlyAdded = recentlyAdded,
            albums = albums,
            artists = artists,
        )
    }

    private fun queryAudioTracks(): List<Track> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.SIZE,
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf(MIN_TRACK_DURATION_MS.toString())
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val results = mutableListOf<Track>()

        try {
            contentResolver.query(
                audioCollectionUri,
                projection,
                selection,
                selectionArgs,
                sortOrder,
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                val titleIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val albumIdIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val durationIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val trackNoIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
                val dateAddedIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val mimeIdx = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val sizeIdx = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)

                if (idIdx < 0) return emptyList()

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val contentUri = ContentUris.withAppendedId(audioCollectionUri, id)
                    val albumId = if (albumIdIdx >= 0) cursor.getLong(albumIdIdx) else -1L
                    val albumArtUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(albumArtBaseUri, albumId)
                    } else {
                        null
                    }

                    val rawTitle = if (titleIdx >= 0) cursor.getString(titleIdx) else null
                    val rawArtist = if (artistIdx >= 0) cursor.getString(artistIdx) else null
                    val rawAlbum = if (albumIdx >= 0) cursor.getString(albumIdx) else null

                    val artist = rawArtist
                        ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                        ?: "Unknown Artist"
                    val album = rawAlbum
                        ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                        ?: "Unknown Album"
                    val title = rawTitle
                        ?.takeIf { it.isNotBlank() }
                        ?: "Untitled Track"

                    results.add(
                        Track(
                            id = id,
                            uri = contentUri,
                            artwork = TrackArtwork(
                                trackUri = contentUri,
                                albumArtUri = albumArtUri,
                            ),
                            title = title,
                            artist = artist,
                            album = album,
                            albumId = albumId,
                            durationMs = if (durationIdx >= 0) cursor.getLong(durationIdx).coerceAtLeast(0L) else 0L,
                            trackNumber = if (trackNoIdx >= 0) cursor.getInt(trackNoIdx) else 0,
                            dateAddedSec = if (dateAddedIdx >= 0) cursor.getLong(dateAddedIdx) else 0L,
                            mimeType = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else "",
                            sizeBytes = if (sizeIdx >= 0) cursor.getLong(sizeIdx).coerceAtLeast(0L) else 0L,
                        ),
                    )
                }
            }
        } catch (_: SecurityException) {
            return emptyList()
        }

        return results
    }

    private companion object {
        const val MIN_TRACK_DURATION_MS = 5_000L
    }
}
