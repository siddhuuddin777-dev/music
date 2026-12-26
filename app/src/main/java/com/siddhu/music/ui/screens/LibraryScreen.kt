package com.siddhu.music.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siddhu.music.data.model.LibrarySnapshot
import com.siddhu.music.data.model.Track
import com.siddhu.music.player.PlaybackUiState
import com.siddhu.music.theme.MusicColors
import com.siddhu.music.ui.components.ArtworkImage
import com.siddhu.music.ui.components.PermissionPromptCard
import com.siddhu.music.ui.components.TrackRow
import com.siddhu.music.ui.components.rememberMusicHaptics

private enum class LibraryFilter(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
}

@Composable
fun LibraryScreen(
    hasAudioPermission: Boolean,
    permanentlyDenied: Boolean,
    library: LibrarySnapshot,
    playbackState: PlaybackUiState,
    topPadding: Dp,
    bottomPadding: Dp,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
) {
    val haptics = rememberMusicHaptics()
    var activeFilter by remember { mutableStateOf(LibraryFilter.SONGS) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicColors.Black),
        contentPadding = PaddingValues(top = topPadding + 12.dp, bottom = bottomPadding),
    ) {
        item(key = "library_header", contentType = "header") {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall,
                )
                if (hasAudioPermission && library.tracks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${library.tracks.size} songs · ${library.albums.size} albums",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MusicColors.TextSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (!hasAudioPermission) {
            item(key = "lib_perm", contentType = "prompt") {
                PermissionPromptCard(
                    permanentlyDenied = permanentlyDenied,
                    onRequestPermission = onRequestPermission,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
            return@LazyColumn
        }

        item(key = "library_filter", contentType = "segmented_control") {
            SegmentedFilterBar(
                selected = activeFilter,
                onSelect = {
                    if (it != activeFilter) {
                        haptics.tabSelect()
                        activeFilter = it
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (library.tracks.isEmpty()) {
            item(key = "empty_lib", contentType = "empty") {
                EmptyLibraryMessage(
                    title = "Your Library Is Empty",
                    subtitle = "Local songs detected by Android MediaStore will appear here automatically.",
                )
            }
            return@LazyColumn
        }

        when (activeFilter) {
            LibraryFilter.SONGS -> {
                itemsIndexed(
                    items = library.tracks,
                    key = { _, track -> "lib_song_${track.id}" },
                    contentType = { _, _ -> "track_row" },
                ) { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = playbackState.currentTrack?.id == track.id,
                        isPlaying = playbackState.isPlaying,
                        showDivider = index < library.tracks.lastIndex,
                        onClick = { onPlayQueue(library.tracks, index) },
                    )
                }
            }

            LibraryFilter.ALBUMS -> {
                itemsIndexed(
                    items = library.albums,
                    key = { _, album -> "lib_album_${album.id}_${album.title}" },
                    contentType = { _, _ -> "group_row" },
                ) { index, album ->
                    GroupRow(
                        title = album.title,
                        subtitle = "${album.artist} · ${album.trackCount} ${if (album.trackCount == 1) "song" else "songs"}",
                        artwork = album.artwork,
                        showDivider = index < library.albums.lastIndex,
                        onClick = {
                            haptics.tap()
                            onPlayQueue(album.tracks, 0)
                        },
                    )
                }
            }

            LibraryFilter.ARTISTS -> {
                itemsIndexed(
                    items = library.artists,
                    key = { _, artist -> "lib_artist_${artist.name}" },
                    contentType = { _, _ -> "group_row" },
                ) { index, artist ->
                    GroupRow(
                        title = artist.name,
                        subtitle = "${artist.albumCount} ${if (artist.albumCount == 1) "album" else "albums"} · ${artist.trackCount} ${if (artist.trackCount == 1) "song" else "songs"}",
                        artwork = artist.artwork,
                        showDivider = index < library.artists.lastIndex,
                        onClick = {
                            haptics.tap()
                            onPlayQueue(artist.tracks, 0)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedFilterBar(
    selected: LibraryFilter,
    onSelect: (LibraryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = LibraryFilter.entries
    val containerShape = RoundedCornerShape(14.dp)
    val pillShape = RoundedCornerShape(11.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(containerShape)
            .background(MusicColors.SurfaceCard)
            .padding(3.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val slotWidth = maxWidth / entries.size
            val selectedIndex = entries.indexOf(selected).coerceAtLeast(0)
            val offset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
                label = "segmentOffset",
            )

            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .background(Color.White.copy(alpha = 0.14f)),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                entries.forEach { item ->
                    val isSelected = item == selected
                    val color by animateColorAsState(
                        targetValue = if (isSelected) MusicColors.TextPrimary else MusicColors.TextSecondary,
                        label = "segmentText_${item.name}",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = color,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupRow(
    title: String,
    subtitle: String,
    artwork: com.siddhu.music.data.model.TrackArtwork,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtworkImage(
                artwork = artwork,
                contentDescription = title,
                size = 54.dp,
                cornerRadius = 11.dp,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MusicColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MusicColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 88.dp, end = 20.dp),
                thickness = 0.5.dp,
                color = MusicColors.Hairline,
            )
        }
    }
}
