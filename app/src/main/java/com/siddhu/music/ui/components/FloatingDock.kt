package com.siddhu.music.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.siddhu.music.theme.MusicColors

enum class MusicTab(val label: String) {
    HOME("Home"),
    LIBRARY("Library"),
    SEARCH("Search"),
    ;

    val icon: ImageVector
        get() = when (this) {
            HOME -> MusicIcons.Home
            LIBRARY -> MusicIcons.LibrarySimple
            SEARCH -> MusicIcons.Search
        }
}

/**
 * Apple Music-inspired floating translucent bottom dock with spring active capsule
 * and crisp SegmentTick haptics on tab transitions.
 */
@Composable
fun FloatingDock(
    selectedTab: MusicTab,
    onSelectTab: (MusicTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberMusicHaptics()
    val dockShape = RoundedCornerShape(32.dp)
    val pillShape = RoundedCornerShape(26.dp)
    val tabs = MusicTab.entries

    val strokeBrush = remember {
        Brush.verticalGradient(
            colors = listOf(MusicColors.GlassStrokeTop, MusicColors.GlassStrokeBottom),
        )
    }
    val sheenBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = 0.02f),
                Color.Black.copy(alpha = 0.08f),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(64.dp)
            .shadow(
                elevation = 24.dp,
                shape = dockShape,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .clip(dockShape)
            .background(MusicColors.SurfaceGlass)
            .background(sheenBrush)
            .border(width = 0.75.dp, brush = strokeBrush, shape = dockShape)
            .padding(5.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val slotWidth = maxWidth / tabs.size
            val activeIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * activeIndex,
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "dockIndicatorOffset",
            )

            // Sliding translucent capsule behind the active destination
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .background(Color.White.copy(alpha = 0.11f)),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) MusicColors.Accent else MusicColors.TextSecondary,
                        label = "dockTint_${tab.name}",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                if (!isSelected) {
                                    haptics.tabSelect()
                                    onSelectTab(tab)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = tint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
