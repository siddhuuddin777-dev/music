package com.siddhu.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siddhu.music.theme.MusicColors

@Composable
fun PermissionPromptCard(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMusicHaptics()
    val cardShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(cardShape)
            .background(MusicColors.SurfaceElevated)
            .border(0.75.dp, MusicColors.Hairline, cardShape)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MusicColors.AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MusicIcons.MusicNote,
                contentDescription = null,
                tint = MusicColors.Accent,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Allow Audio Access",
            style = MaterialTheme.typography.headlineSmall,
            color = MusicColors.TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (permanentlyDenied) {
                "Enable music and audio access in Settings to load tracks stored on this device."
            } else {
                "Music plays songs stored directly on your device with instant local playback."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MusicColors.TextSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MusicColors.Accent)
                .clickable {
                    haptics.tap()
                    if (permanentlyDenied) onOpenSettings() else onRequestPermission()
                }
                .padding(horizontal = 28.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (permanentlyDenied) "Open Settings" else "Grant Access",
                style = MaterialTheme.typography.titleMedium,
                color = MusicColors.TextPrimary,
            )
        }
    }
}
