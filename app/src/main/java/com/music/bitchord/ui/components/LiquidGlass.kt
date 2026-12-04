package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.music.bitchord.ui.components.backdrop.Backdrop
import com.music.bitchord.ui.components.backdrop.backdrops.LayerBackdrop

/** Liquid Glass is permanently disabled — the app uses pure Material 3 Expressive surfaces. */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }

/** Retained only for API compatibility with existing callers; unused in M3E mode. */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

internal val LocalGlassExport = compositionLocalOf<LayerBackdrop?> { null }

/** Always false: Apple Liquid Glass is removed in favor of Material 3 Expressive tonal surfaces. */
@Suppress("UNUSED_PARAMETER")
fun isGlassSupported(sdkInt: Int = 0): Boolean = false

internal val GLASS_EDGE_WIDTH = 0.dp
internal val GLASS_EDGE_COLOR = Color.Transparent

@Composable
fun glassContentColor(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun glassIndicatorColor(): Color = MaterialTheme.colorScheme.secondaryContainer

/** Pure Material 3 Expressive tonal surface container. */
@Composable
fun Modifier.lightweightLiquidGlass(
    shape: CornerBasedShape,
    fallbackColor: Color,
): Modifier = clip(shape).background(color = fallbackColor, shape = shape)

/** No-op in pure Material 3 Expressive (no Apple glass rim). */
@Composable
fun Modifier.liquidGlassRim(shape: CornerBasedShape): Modifier = this

/** Pure Material 3 Expressive tonal surface container. */
@Composable
fun Modifier.liquidGlass(
    shape: CornerBasedShape,
    surfaceTint: Color? = null,
): Modifier = clip(shape).background(
    color = surfaceTint ?: MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = shape,
)
