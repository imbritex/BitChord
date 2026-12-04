package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeEffectScope
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/**
 * Pure Material 3 Expressive solid tonal surface replacement — eliminates all
 * glassmorphism / Haze backdrop blur across every caller in one place.
 */
@OptIn(ExperimentalHazeApi::class)
@Suppress("UNUSED_PARAMETER")
fun Modifier.optimizedHazeEffect(
    state: HazeState,
    style: HazeStyle = HazeStyle.Unspecified,
    block: (HazeEffectScope.() -> Unit)? = null,
): Modifier {
    val bg = style.backgroundColor.takeIf { it.isSpecified }
        ?: style.fallbackTint.color.takeIf { it.isSpecified }
        ?: MenuFrostDark
    return background(bg.copy(alpha = 1f))
}

/** Kept for API compatibility; resolves to an opaque surface style with zero blur. */
@Suppress("UNUSED_PARAMETER")
fun menuFrost(fill: Color, alpha: Float = MENU_FROST_ALPHA): HazeStyle = HazeStyle(
    backgroundColor = fill.copy(alpha = 1f),
    tints = emptyList(),
    fallbackTint = HazeTint(fill.copy(alpha = 1f)),
)

/** Solid Material 3 Expressive surface replacement for live frost panels. */
@Suppress("UNUSED_PARAMETER")
fun Modifier.liveMenuFrost(
    state: HazeState,
    fill: Color,
    alpha: Float = MENU_FROST_ALPHA,
): Modifier = background(fill.copy(alpha = 1f))

const val MENU_FROST_ALPHA = 1f

/** Default dark tonal surface fallback when no MaterialTheme colorScheme is in scope. */
val MenuFrostDark = Color(0xFF211F26)
