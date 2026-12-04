package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

private val FADE_RUN = 16.dp

/**
 * Pure Material 3 Expressive top edge scrim: smoothly fades scrolling content
 * into [pageColor] without any glassmorphism or blur passes.
 */
@Composable
fun TopFadeBlur(
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState,
    pageColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(topBarHeight() + FADE_RUN)
            .background(
                Brush.verticalGradient(
                    0f to pageColor,
                    0.68f to pageColor.copy(alpha = 0.88f),
                    1f to Color.Transparent,
                ),
            ),
    )
}

/** Solid Material 3 Expressive top bar container — zero glassmorphism. */
@Composable
fun TopBarBlur(
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(topBarHeight())
            .background(MaterialTheme.colorScheme.surface),
    )
}
