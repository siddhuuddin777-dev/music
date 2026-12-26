package com.siddhu.music.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Crisp haptic helpers tuned for the Nothing Phone (4a) linear actuator.
 */
class MusicHaptics(private val haptic: HapticFeedback) {
    fun tabSelect() {
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    fun tap() {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
    }

    fun transport() {
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
}

@Composable
fun rememberMusicHaptics(): MusicHaptics {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { MusicHaptics(haptic) }
}
