package com.music.bitchord.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.player.PlayerSettings
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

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

/**
 * Material 3 Expressive animated artist container matching the M3E mockup:
 * morphs periodically (5.5s hold) or on press between [ExpressivePolygons.Circle]
 * and [ExpressivePolygons.Cookie12], gently spinning the outer shape with a
 * smooth speed boost on morph while counter-rotating the inner artwork so the
 * photo stays upright.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveMorphingArtistBox(
    modifier: Modifier = Modifier,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val reduceAnimation by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    var autoCookie by remember { mutableStateOf(false) }
    var boostStartNanos by remember { mutableStateOf(-1L) }
    var angle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(reduceAnimation) {
        if (reduceAnimation) return@LaunchedEffect
        while (true) {
            delay(5_500L)
            autoCookie = !autoCookie
            boostStartNanos = System.nanoTime()
        }
    }

    LaunchedEffect(pressed) {
        if (pressed && !reduceAnimation) {
            boostStartNanos = System.nanoTime()
        }
    }

    LaunchedEffect(reduceAnimation) {
        if (reduceAnimation) {
            angle = 0f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val boostElapsedMs = if (boostStartNanos > 0L) (now - boostStartNanos) / 1_000_000f else Float.MAX_VALUE
                    val speed = if (boostElapsedMs in 0f..480f) {
                        val u = boostElapsedMs / 480f
                        val s = sin(PI.toFloat() * u)
                        15f + (420f - 15f) * (s * s)
                    } else {
                        15f
                    }
                    angle = (angle + speed * dt) % 360f
                }
                lastNanos = now
            }
        }
    }

    val morphed = if (pressed) !autoCookie else autoCookie
    val shape = rememberMorphingShape(
        from = ExpressivePolygons.Circle,
        to = ExpressivePolygons.Cookie12,
        morphed = morphed,
    )

    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = angle }
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = -angle },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** Expressive shape catalog for quick, consistent M3E styling across screens. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ExpressivePolygons {
    val Circle: RoundedPolygon get() = MaterialShapes.Circle
    val Cookie: RoundedPolygon get() = MaterialShapes.Cookie9Sided
    val Cookie12: RoundedPolygon get() = MaterialShapes.Cookie12Sided
    val Cookie7: RoundedPolygon get() = MaterialShapes.Cookie7Sided
    val Cookie6: RoundedPolygon get() = MaterialShapes.Cookie6Sided
    val SoftBurst: RoundedPolygon get() = MaterialShapes.Sunny
    val SoftBurstM3: RoundedPolygon get() = MaterialShapes.SoftBurst
    val Flower: RoundedPolygon get() = MaterialShapes.Flower
    val Puffy: RoundedPolygon get() = MaterialShapes.Puffy
    val Clover: RoundedPolygon get() = MaterialShapes.Cookie4Sided
    val Square: RoundedPolygon get() = MaterialShapes.Square
    val Gem: RoundedPolygon get() = MaterialShapes.Gem
    val Arch: RoundedPolygon get() = MaterialShapes.Arch
    val Pill: RoundedPolygon get() = MaterialShapes.Pill
}
