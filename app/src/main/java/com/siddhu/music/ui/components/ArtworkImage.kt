package com.siddhu.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.siddhu.music.data.model.TrackArtwork
import com.siddhu.music.theme.MusicColors

/**
 * Downsampled squircle album artwork loader backed by Coil 3 + ContentResolver.loadThumbnail.
 */
@Composable
fun ArtworkImage(
    artwork: TrackArtwork?,
    contentDescription: String?,
    size: Dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pixelSize = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(64) }
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val model = remember(artwork, pixelSize) {
        artwork?.let {
            ImageRequest.Builder(context)
                .data(it)
                .size(Size(pixelSize, pixelSize))
                .build()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MusicColors.SurfaceCard),
        contentAlignment = Alignment.Center,
    ) {
        if (model == null) {
            ArtworkFallback(size = size)
        } else {
            SubcomposeAsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { ArtworkFallback(size = size) },
                error = { ArtworkFallback(size = size) },
            )
        }
    }
}

@Composable
private fun ArtworkFallback(size: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicColors.SurfaceCard),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MusicIcons.MusicNote,
            contentDescription = null,
            tint = MusicColors.TextTertiary,
            modifier = Modifier.size((size * 0.42f).coerceIn(16.dp, 48.dp)),
        )
    }
}
