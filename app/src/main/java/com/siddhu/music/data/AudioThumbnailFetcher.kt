package com.siddhu.music.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.os.CancellationSignal
import android.util.Size
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.key.Keyer
import coil3.request.Options
import coil3.size.Dimension
import coil3.size.pxOrElse
import com.siddhu.music.data.model.TrackArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TrackArtworkKeyer : Keyer<TrackArtwork> {
    override fun key(data: TrackArtwork, options: Options): String {
        val w = options.size.width.pxOrElse { DEFAULT_SIZE_PX }
        val h = options.size.height.pxOrElse { DEFAULT_SIZE_PX }
        return "track_art:${data.trackUri}:${w}x${h}"
    }

    private companion object {
        const val DEFAULT_SIZE_PX = 256
    }
}

/**
 * Loads album art via ContentResolver.loadThumbnail so Android's media provider returns
 * pre-downsampled bitmaps directly at the requested Compose layout size — preventing
 * full-resolution embedded cover allocations on 120Hz scrolling lists.
 */
class AudioThumbnailFetcher(
    private val contentResolver: ContentResolver,
    private val data: TrackArtwork,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult? = withContext(Dispatchers.IO) {
        val widthPx = when (val w = options.size.width) {
            is Dimension.Pixels -> w.px.coerceIn(MIN_THUMB_PX, MAX_THUMB_PX)
            else -> DEFAULT_THUMB_PX
        }
        val heightPx = when (val h = options.size.height) {
            is Dimension.Pixels -> h.px.coerceIn(MIN_THUMB_PX, MAX_THUMB_PX)
            else -> DEFAULT_THUMB_PX
        }
        val targetSize = Size(widthPx, heightPx)

        val bitmap = loadThumbnailSafe(data.trackUri, targetSize)
            ?: data.albumArtUri?.let { loadThumbnailSafe(it, targetSize) }
            ?: return@withContext null

        ImageFetchResult(
            image = bitmap.asImage(),
            isSampled = true,
            dataSource = DataSource.DISK,
        )
    }

    private fun loadThumbnailSafe(uri: android.net.Uri, size: Size): Bitmap? {
        return try {
            contentResolver.loadThumbnail(uri, size, CancellationSignal())
        } catch (_: Exception) {
            null
        }
    }

    class Factory(
        private val contentResolver: ContentResolver,
    ) : Fetcher.Factory<TrackArtwork> {
        override fun create(
            data: TrackArtwork,
            options: Options,
            imageLoader: ImageLoader,
        ): Fetcher = AudioThumbnailFetcher(contentResolver, data, options)
    }

    private companion object {
        const val MIN_THUMB_PX = 64
        const val DEFAULT_THUMB_PX = 256
        const val MAX_THUMB_PX = 768
    }
}
