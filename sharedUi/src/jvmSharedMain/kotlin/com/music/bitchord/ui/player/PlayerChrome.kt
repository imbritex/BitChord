package com.music.bitchord.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Glassmorphism/blended chrome is disabled in pure Material 3 Expressive mode:
 * all player controls draw cleanly with album-adapted M3E color roles.
 */
internal val LocalPlayerChrome = compositionLocalOf { false }

internal val LocalChromeSoftened = compositionLocalOf { false }

internal const val CHROME_FULL_ALPHA = 1f

@Composable
@ReadOnlyComposable
internal fun chromeWhite(alpha: Float): Color = Color.White.copy(alpha = alpha)

internal val VibrantChromeInk = Color.White

/** No-op in pure Material 3 Expressive (no glass additive blending). */
@Suppress("UNUSED_PARAMETER")
fun Modifier.additiveChrome(enabled: Boolean): Modifier = this

/** No-op in pure Material 3 Expressive (no color-dodge glass blending). */
@Suppress("UNUSED_PARAMETER")
internal fun Modifier.vibrantChrome(enabled: Boolean): Modifier = this
