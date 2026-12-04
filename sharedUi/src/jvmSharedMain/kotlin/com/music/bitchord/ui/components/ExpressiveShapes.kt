package com.music.bitchord.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.player.PlayerSettings

/**
 * A [Shape] driven by Material 3 Expressive's [Morph] between two normalized
 * [RoundedPolygon]s from [MaterialShapes].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MorphingPolygonShape(
    private val morph: Morph,
    private val progress: Float,
    private val startAngle: Int = 0,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = morph.toPath(
            progress = progress.coerceIn(0f, 1f),
            path = Path(),
            startAngle = startAngle,
        )
        val scaleMatrix = Matrix().apply { scale(x = size.width, y = size.height) }
        path.transform(scaleMatrix)
        path.translate(size.center - path.getBounds().center)
        return Outline.Generic(path)
    }
}

/**
 * Smoothly morphs between [from] and [to] Material 3 Expressive [RoundedPolygon]s
 * using [MaterialTheme.motionScheme]'s expressive spatial spring.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberMorphingShape(
    from: RoundedPolygon,
    to: RoundedPolygon,
    morphed: Boolean,
    startAngle: Int = 0,
): Shape {
    val reduceAnimation by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val morph = remember(from, to) { Morph(from, to) }
    val progress by animateFloatAsState(
        targetValue = if (morphed) 1f else 0f,
        animationSpec = if (reduceAnimation) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "m3ePolygonMorph",
    )
    return remember(morph, progress, startAngle) {
        MorphingPolygonShape(morph, progress, startAngle)
    }
}

/** Expressive shape catalog for quick, consistent M3E styling across screens. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ExpressivePolygons {
    val Circle: RoundedPolygon get() = MaterialShapes.Circle
    val Cookie: RoundedPolygon get() = MaterialShapes.Cookie9Sided
    val Cookie6: RoundedPolygon get() = MaterialShapes.Cookie6Sided
    val SoftBurst: RoundedPolygon get() = MaterialShapes.Sunny
    val Clover: RoundedPolygon get() = MaterialShapes.Cookie4Sided
    val Square: RoundedPolygon get() = MaterialShapes.Square
    val Gem: RoundedPolygon get() = MaterialShapes.Gem
    val Arch: RoundedPolygon get() = MaterialShapes.Arch
    val Pill: RoundedPolygon get() = MaterialShapes.Pill
}
