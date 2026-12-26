package com.siddhu.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siddhu.music.data.model.LibrarySnapshot
import com.siddhu.music.data.model.Track
import com.siddhu.music.player.PlaybackUiState
import com.siddhu.music.theme.MusicColors
import com.siddhu.music.ui.components.ArtworkImage
import com.siddhu.music.ui.components.MusicIcons
import com.siddhu.music.ui.components.PermissionPromptCard
import com.siddhu.music.ui.components.TrackRow
import com.siddhu.music.ui.components.rememberMusicHaptics

@Composable
fun HomeScreen(
    hasAudioPermission: Boolean,
    permanentlyDenied: Boolean,
    library: LibrarySnapshot,
    isLoading: Boolean,
    playbackState: PlaybackUiState,
    topPadding: Dp,
    bottomPadding: Dp,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onShuffleAll: () -> Unit,
) {
    val haptics = rememberMusicHaptics()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicColors.Black),
        contentPadding = PaddingValues(top = topPadding + 12.dp, bottom = bottomPadding),
    ) {
        item(key = "home_header", contentType = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Home",
                    style = MaterialTheme.typography.displaySmall,
                )

                playbackState.connectedOutputName?.let { deviceName ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MusicColors.SurfaceCard)
                            .border(0.5.dp, MusicColors.Hairline, RoundedCornerShape(50))
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = MusicIcons.Headphones,
                            contentDescription = null,
                            tint = MusicColors.Accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = deviceName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MusicColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        if (!hasAudioPermission) {
            item(key = "permission_prompt", contentType = "prompt") {
                PermissionPromptCard(
                    permanentlyDenied = permanentlyDenied,
                    onRequestPermission = onRequestPermission,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
            return@LazyColumn
        }

        if (!isLoading && library.tracks.isEmpty()) {
            item(key = "empty_home", contentType = "empty") {
                EmptyLibraryMessage(
                    title = "No Audio Files Found",
                    subtitle = "Add MP3, FLAC, AAC, or M4A tracks to your device Music folder to start listening.",
                )
            }
            return@LazyColumn
        }

        if (library.recentlyAdded.isNotEmpty()) {
            item(key = "recent_header", contentType = "section_header") {
                Text(
                    text = "Recently Added",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "recent_carousel", contentType = "carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(
                        items = library.recentlyAdded,
                        key = { _, track -> "recent_${track.id}" },
                        contentType = { _, _ -> "recent_card" },
                    ) { index, track ->
                        RecentTrackCard(
                            track = track,
                            isCurrent = playbackState.currentTrack?.id == track.id,
                            onClick = {
                                haptics.tap()
                                onPlayQueue(library.recentlyAdded, index)
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        if (library.tracks.isNotEmpty()) {
            item(key = "quick_play_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Songs",
                        style = MaterialTheme.typography.headlineSmall,
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MusicColors.AccentSoft)
                            .clickable {
                                haptics.transport()
                                onShuffleAll()
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = MusicIcons.Shuffle,
                            contentDescription = null,
                            tint = MusicColors.Accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Shuffle",
                            style = MaterialTheme.typography.labelMedium,
                            color = MusicColors.Accent,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            itemsIndexed(
                items = library.tracks,
                key = { _, track -> "home_track_${track.id}" },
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
    }
}

@Composable
private fun RecentTrackCard(
    track: Track,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        ArtworkImage(
            artwork = track.artwork,
            contentDescription = track.title,
            size = 156.dp,
            cornerRadius = 16.dp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (isCurrent) MusicColors.Accent else MusicColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = MusicColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun EmptyLibraryMessage(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MusicColors.SurfaceCard),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MusicIcons.MusicNote,
                contentDescription = null,
                tint = MusicColors.TextTertiary,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MusicColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MusicColors.TextSecondary,
        )
    }
}
