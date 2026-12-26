package com.siddhu.music.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AmoledColorScheme = darkColorScheme(
    primary = MusicColors.Accent,
    onPrimary = MusicColors.TextPrimary,
    primaryContainer = MusicColors.AccentSoft,
    onPrimaryContainer = MusicColors.Accent,
    secondary = MusicColors.TextSecondary,
    onSecondary = MusicColors.Black,
    background = MusicColors.Black,
    onBackground = MusicColors.TextPrimary,
    surface = MusicColors.Black,
    onSurface = MusicColors.TextPrimary,
    surfaceVariant = MusicColors.SurfaceCard,
    onSurfaceVariant = MusicColors.TextSecondary,
    outline = MusicColors.Hairline,
    outlineVariant = MusicColors.Hairline,
)

@Composable
fun MusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmoledColorScheme,
        typography = MusicTypography,
        content = content,
    )
}
