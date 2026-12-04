package com.music.bitchord.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.model.PLAYER_ART_PX
import com.music.bitchord.ui.player.PlayerPlatform

/**
 * Generates a full Material 3 Expressive dark tonal [ColorScheme] adapted to
 * the album artwork's predominant color so the entire player — controls, wavy
 * progress bar, tabs, sheets, lyrics, queue, and ⋯ menu — harmonizes with the
 * currently playing cover.
 */
@Composable
fun rememberAlbumExpressiveColorScheme(imageUrl: String?): ColorScheme {
    val palette = rememberArtworkPalette(
        imageUrl = imageUrl,
        dark = true,
        artPx = PLAYER_ART_PX,
    )
    val base = MaterialTheme.colorScheme
    val reduceAnimation by PlayerPlatform.host.settings.reduceAnimation.collectAsStateWithLifecycle()
    val spec: AnimationSpec<Color> = if (reduceAnimation) snap() else tween(450)

    // Seed accent & rich deep tonal surface ramp derived from the album's predominant hue
    val seed = palette.accent
    val bgSeed = palette.background
    val washSeed = palette.wash

    val primaryTarget = ensureBrightAccent(seed)
    val onPrimaryTarget = if (primaryTarget.luminance() > 0.42f) Color(0xFF141218) else Color.White
    val primaryContainerTarget = lerp(bgSeed, seed, 0.42f).copy(alpha = 1f)
    val onPrimaryContainerTarget = if (primaryContainerTarget.luminance() > 0.48f) Color(0xFF121016) else Color(0xFFF6F2FF)

    val secondaryTarget = lerp(primaryTarget, Color(0xFFE6E0E9), 0.30f)
    val secondaryContainerTarget = lerp(bgSeed, washSeed, 0.55f).let { lerp(it, seed, 0.24f) }
    val onSecondaryContainerTarget = Color(0xFFF3EFF8)

    val tertiaryTarget = lerp(primaryTarget, Color(0xFFFFD8E4), 0.35f)
    val tertiaryContainerTarget = lerp(bgSeed, tertiaryTarget, 0.30f)
    val onTertiaryContainerTarget = Color(0xFFFFF0F5)

    val surfaceTarget = lerp(Color(0xFF0E0C12), bgSeed, 0.72f)
    val surfaceLowestTarget = lerp(Color(0xFF08070B), bgSeed, 0.55f)
    val surfaceLowTarget = lerp(surfaceTarget, washSeed, 0.20f)
    val surfaceContainerTarget = lerp(surfaceTarget, washSeed, 0.34f)
    val surfaceHighTarget = lerp(surfaceTarget, washSeed, 0.48f).let { lerp(it, seed, 0.10f) }
    val surfaceHighestTarget = lerp(surfaceTarget, washSeed, 0.62f).let { lerp(it, seed, 0.16f) }

    val onSurfaceTarget = Color(0xFFF5F2F8)
    val onSurfaceVariantTarget = lerp(Color(0xFFC8C2CE), primaryTarget, 0.22f)
    val outlineTarget = lerp(Color(0xFF8E8896), primaryTarget, 0.25f)
    val outlineVariantTarget = lerp(surfaceHighTarget, Color.White, 0.14f)

    val primary by animateColorAsState(primaryTarget, spec, label = "albumPrimary")
    val onPrimary by animateColorAsState(onPrimaryTarget, spec, label = "albumOnPrimary")
    val primaryContainer by animateColorAsState(primaryContainerTarget, spec, label = "albumPrimaryContainer")
    val onPrimaryContainer by animateColorAsState(onPrimaryContainerTarget, spec, label = "albumOnPrimaryContainer")
    val secondary by animateColorAsState(secondaryTarget, spec, label = "albumSecondary")
    val secondaryContainer by animateColorAsState(secondaryContainerTarget, spec, label = "albumSecondaryContainer")
    val onSecondaryContainer by animateColorAsState(onSecondaryContainerTarget, spec, label = "albumOnSecondaryContainer")
    val tertiary by animateColorAsState(tertiaryTarget, spec, label = "albumTertiary")
    val tertiaryContainer by animateColorAsState(tertiaryContainerTarget, spec, label = "albumTertiaryContainer")
    val onTertiaryContainer by animateColorAsState(onTertiaryContainerTarget, spec, label = "albumOnTertiaryContainer")
    val surface by animateColorAsState(surfaceTarget, spec, label = "albumSurface")
    val surfaceLowest by animateColorAsState(surfaceLowestTarget, spec, label = "albumSurfaceLowest")
    val surfaceLow by animateColorAsState(surfaceLowTarget, spec, label = "albumSurfaceLow")
    val surfaceContainer by animateColorAsState(surfaceContainerTarget, spec, label = "albumSurfaceContainer")
    val surfaceHigh by animateColorAsState(surfaceHighTarget, spec, label = "albumSurfaceHigh")
    val surfaceHighest by animateColorAsState(surfaceHighestTarget, spec, label = "albumSurfaceHighest")
    val onSurfaceVariant by animateColorAsState(onSurfaceVariantTarget, spec, label = "albumOnSurfaceVariant")
    val outline by animateColorAsState(outlineTarget, spec, label = "albumOutline")
    val outlineVariant by animateColorAsState(outlineVariantTarget, spec, label = "albumOutlineVariant")

    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = Color(0xFF1E1A24),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = Color(0xFF2B151E),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = surface,
        onBackground = onSurfaceTarget,
        surface = surface,
        onSurface = onSurfaceTarget,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceLowest,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = outline,
        outlineVariant = outlineVariant,
        error = base.error,
        onError = base.onError,
        errorContainer = base.errorContainer,
        onErrorContainer = base.onErrorContainer,
    )
}

/** Lifts dark artwork accents so primary controls and wavy seek bars pop with M3E contrast. */
private fun ensureBrightAccent(color: Color): Color {
    val lum = color.luminance()
    return when {
        lum < 0.25f -> lerp(color, Color.White, 0.50f)
        lum < 0.45f -> lerp(color, Color.White, 0.28f)
        else -> color
    }
}
