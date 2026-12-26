package com.siddhu.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siddhu.music.data.model.Track
import com.siddhu.music.player.PlaybackUiState
import com.siddhu.music.theme.MusicColors
import com.siddhu.music.ui.components.MusicIcons
import com.siddhu.music.ui.components.PermissionPromptCard
import com.siddhu.music.ui.components.TrackRow
import com.siddhu.music.ui.components.rememberMusicHaptics

@Composable
fun SearchScreen(
    hasAudioPermission: Boolean,
    permanentlyDenied: Boolean,
    query: String,
    results: List<Track>,
    playbackState: PlaybackUiState,
    topPadding: Dp,
    bottomPadding: Dp,
    onQueryChange: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
) {
    val haptics = rememberMusicHaptics()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicColors.Black),
        contentPadding = PaddingValues(top = topPadding + 12.dp, bottom = bottomPadding),
    ) {
        item(key = "search_header", contentType = "header") {
            Text(
                text = "Search",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (!hasAudioPermission) {
            item(key = "search_perm", contentType = "prompt") {
                PermissionPromptCard(
                    permanentlyDenied = permanentlyDenied,
                    onRequestPermission = onRequestPermission,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
            return@LazyColumn
        }

        item(key = "search_bar", contentType = "search_bar") {
            val pillShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
                    .clip(pillShape)
                    .background(MusicColors.SurfaceCard)
                    .border(0.75.dp, MusicColors.Hairline, pillShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = MusicIcons.Search,
                    contentDescription = null,
                    tint = MusicColors.TextSecondary,
                    modifier = Modifier.size(19.dp),
                )

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Songs, artists, albums",
                            style = MaterialTheme.typography.titleMedium,
                            color = MusicColors.TextTertiary,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            color = MusicColors.TextPrimary,
                        ),
                        cursorBrush = SolidColor(MusicColors.Accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MusicColors.Hairline)
                            .clickable {
                                haptics.tap()
                                onQueryChange("")
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MusicIcons.Close,
                            contentDescription = "Clear search",
                            tint = MusicColors.TextSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (query.isBlank()) {
            item(key = "search_idle", contentType = "hint") {
                Text(
                    text = "Search instantly across your local library.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MusicColors.TextTertiary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
            return@LazyColumn
        }

        if (results.isEmpty()) {
            item(key = "search_empty", contentType = "empty") {
                EmptyLibraryMessage(
                    title = "No Matches",
                    subtitle = "No songs, artists, or albums matched \"$query\".",
                )
            }
            return@LazyColumn
        }

        itemsIndexed(
            items = results,
            key = { _, track -> "search_${track.id}" },
            contentType = { _, _ -> "track_row" },
        ) { index, track ->
            TrackRow(
                track = track,
                isCurrent = playbackState.currentTrack?.id == track.id,
                isPlaying = playbackState.isPlaying,
                showDivider = index < results.lastIndex,
                onClick = { onPlayQueue(results, index) },
            )
        }
    }
}
