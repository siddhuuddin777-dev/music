package com.siddhu.music

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.allowHardware
import coil3.request.crossfade
import com.siddhu.music.data.AudioThumbnailFetcher
import com.siddhu.music.data.TrackArtworkKeyer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MusicApp : Application(), SingletonImageLoader.Factory {

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(TrackArtworkKeyer())
                add(AudioThumbnailFetcher.Factory(context.contentResolver))
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("artwork_cache"))
                    .maxSizeBytes(64L * 1024L * 1024L)
                    .build()
            }
            .allowHardware(true)
            .crossfade(140)
            .build()
    }
}
