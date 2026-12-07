/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon

/** Convenience accessors for all [MaterialShapes] polygons used across Forma components. */
object FormaMaterialShapes {
    val Circle: RoundedPolygon get() = MaterialShapes.Circle
    val Square: RoundedPolygon get() = MaterialShapes.Square
    val Slanted: RoundedPolygon get() = MaterialShapes.Slanted
    val Arch: RoundedPolygon get() = MaterialShapes.Arch
    val Fan: RoundedPolygon get() = MaterialShapes.Fan
    val Arrow: RoundedPolygon get() = MaterialShapes.Arrow
    val SemiCircle: RoundedPolygon get() = MaterialShapes.SemiCircle
    val Oval: RoundedPolygon get() = MaterialShapes.Oval
    val Pill: RoundedPolygon get() = MaterialShapes.Pill
    val Triangle: RoundedPolygon get() = MaterialShapes.Triangle
    val Diamond: RoundedPolygon get() = MaterialShapes.Diamond
    val ClamShell: RoundedPolygon get() = MaterialShapes.ClamShell
    val Pentagon: RoundedPolygon get() = MaterialShapes.Pentagon
    val Gem: RoundedPolygon get() = MaterialShapes.Gem
    val Sunny: RoundedPolygon get() = MaterialShapes.Sunny
    val VerySunny: RoundedPolygon get() = MaterialShapes.VerySunny
    val Cookie4Sided: RoundedPolygon get() = MaterialShapes.Cookie4Sided
    val Cookie6Sided: RoundedPolygon get() = MaterialShapes.Cookie6Sided
    val Cookie7Sided: RoundedPolygon get() = MaterialShapes.Cookie7Sided
    val Cookie9Sided: RoundedPolygon get() = MaterialShapes.Cookie9Sided
    val Cookie12Sided: RoundedPolygon get() = MaterialShapes.Cookie12Sided
    val Clover4Leaf: RoundedPolygon get() = MaterialShapes.Clover4Leaf
    val Clover8Leaf: RoundedPolygon get() = MaterialShapes.Clover8Leaf
    val Burst: RoundedPolygon get() = MaterialShapes.Burst
    val SoftBurst: RoundedPolygon get() = MaterialShapes.SoftBurst
    val Boom: RoundedPolygon get() = MaterialShapes.Boom
    val SoftBoom: RoundedPolygon get() = MaterialShapes.SoftBoom
    val Flower: RoundedPolygon get() = MaterialShapes.Flower
    val Puffy: RoundedPolygon get() = MaterialShapes.Puffy
    val PuffyDiamond: RoundedPolygon get() = MaterialShapes.PuffyDiamond
    val PixelCircle: RoundedPolygon get() = MaterialShapes.PixelCircle
    val PixelTriangle: RoundedPolygon get() = MaterialShapes.PixelTriangle
    val Ghostish: RoundedPolygon get() = MaterialShapes.Ghostish
    val Heart: RoundedPolygon get() = MaterialShapes.Heart
    val Bun: RoundedPolygon get() = MaterialShapes.Bun

    val AvatarPolygons: List<RoundedPolygon>
        get() = listOf(Circle, Cookie9Sided, Clover4Leaf, Arch, Pill, Gem, Sunny, PixelCircle)

    val IncomingCallPulse: List<RoundedPolygon>
        get() = listOf(Circle, Cookie9Sided, Clover4Leaf, Circle)

    val AvatarMorphStart: RoundedPolygon get() = Circle
    val AvatarMorphEnd: RoundedPolygon get() = Cookie9Sided
}

/**
 * Enumeration of all expressive avatar clip shapes exposed in settings.
 *
 * Each entry carries a stable [id] for persistence and a human-readable [label]
 * displayed in the shape picker UI.
 */
enum class FormaExpressiveAvatarShape(val id: Int, val label: String) {
    SQUIRCLE(0, "Squircle"),
    CIRCLE(1, "Circle"),
    SQUARE(2, "Square"),
    SLANTED(3, "Slanted"),
    ARCH(4, "Arch"),
    SEMICIRCLE(5, "Semicircle"),
    OVAL(6, "Oval"),
    PILL(7, "Pill"),
    TRIANGLE(8, "Triangle"),
    ARROW(9, "Arrow"),
    FAN(10, "Fan"),
    DIAMOND(11, "Diamond"),
    CLAMSHELL(12, "Clamshell"),
    PENTAGON(13, "Pentagon"),
    GEM(14, "Gem"),
    SUNNY(15, "Sunny"),
    VERY_SUNNY(16, "Very sunny"),
    COOKIE_4(17, "4-sided cookie"),
    COOKIE_6(18, "6-sided cookie"),
    COOKIE_7(19, "7-sided cookie"),
    COOKIE_9(20, "9-sided cookie"),
    COOKIE_12(21, "12-sided cookie"),
    CLOVER_4(22, "4-leaf clover"),
    CLOVER_8(23, "8-leaf clover"),
    BURST(24, "Burst"),
    SOFT_BURST(25, "Soft burst"),
    BOOM(26, "Boom"),
    SOFT_BOOM(27, "Soft boom"),
    FLOWER(28, "Flower"),
    PUFFY(29, "Puffy"),
    PUFFY_DIAMOND(30, "Puffy diamond"),
    GHOSTISH(31, "Ghost-ish"),
    PIXEL_CIRCLE(32, "Pixel circle"),
    PIXEL_TRIANGLE(33, "Pixel triangle"),
    BUN(34, "Bun"),
    HEART(35, "Heart");

    companion object {
        fun fromId(id: Int): FormaExpressiveAvatarShape =
            entries.firstOrNull { it.id == id } ?: SQUIRCLE
    }
}

const val FORMA_AVATAR_SHAPE_SQUIRCLE: Int = 0
const val FORMA_AVATAR_SHAPE_CIRCLE: Int = 1
const val FORMA_AVATAR_SHAPE_COOKIE_9: Int = 20

/** Resolves a [FormaExpressiveAvatarShape] index to a Compose [Shape]. 0 = squircle (Material `large`). */
@Composable
fun formaAvatarShape(shapeIndex: Int): Shape = when (shapeIndex) {
    0 -> MaterialTheme.shapes.large
    1 -> CircleShape
    2 -> FormaMaterialShapes.Square.toShape()
    3 -> FormaMaterialShapes.Slanted.toShape()
    4 -> FormaMaterialShapes.Arch.toShape()
    5 -> FormaMaterialShapes.SemiCircle.toShape()
    6 -> FormaMaterialShapes.Oval.toShape()
    7 -> FormaMaterialShapes.Pill.toShape()
    8 -> FormaMaterialShapes.Triangle.toShape()
    9 -> FormaMaterialShapes.Arrow.toShape()
    10 -> FormaMaterialShapes.Fan.toShape()
    11 -> FormaMaterialShapes.Diamond.toShape()
    12 -> FormaMaterialShapes.ClamShell.toShape()
    13 -> FormaMaterialShapes.Pentagon.toShape()
    14 -> FormaMaterialShapes.Gem.toShape()
    15 -> FormaMaterialShapes.Sunny.toShape()
    16 -> FormaMaterialShapes.VerySunny.toShape()
    17 -> FormaMaterialShapes.Cookie4Sided.toShape()
    18 -> FormaMaterialShapes.Cookie6Sided.toShape()
    19 -> FormaMaterialShapes.Cookie7Sided.toShape()
    20 -> FormaMaterialShapes.Cookie9Sided.toShape()
    21 -> FormaMaterialShapes.Cookie12Sided.toShape()
    22 -> FormaMaterialShapes.Clover4Leaf.toShape()
    23 -> FormaMaterialShapes.Clover8Leaf.toShape()
    24 -> FormaMaterialShapes.Burst.toShape()
    25 -> FormaMaterialShapes.SoftBurst.toShape()
    26 -> FormaMaterialShapes.Boom.toShape()
    27 -> FormaMaterialShapes.SoftBoom.toShape()
    28 -> FormaMaterialShapes.Flower.toShape()
    29 -> FormaMaterialShapes.Puffy.toShape()
    30 -> FormaMaterialShapes.PuffyDiamond.toShape()
    31 -> FormaMaterialShapes.Ghostish.toShape()
    32 -> FormaMaterialShapes.PixelCircle.toShape()
    33 -> FormaMaterialShapes.PixelTriangle.toShape()
    34 -> FormaMaterialShapes.Bun.toShape()
    35 -> FormaMaterialShapes.Heart.toShape()
    else -> MaterialTheme.shapes.large
}

@Composable
fun formaPolygonShape(polygon: RoundedPolygon): Shape = polygon.toShape()

/**
 * A [Shape] that interpolates between two [RoundedPolygon]s via [Morph].
 *
 * The [progress] lambda (0 → start, 1 → end) is evaluated during outline
 * creation, allowing the shape to animate smoothly between two geometric forms.
 */
class FormaMorphShape(
    private val morph: Morph,
    private val progress: () -> Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect.Zero)
        val p = progress()
        if (p.isNaN()) return Outline.Rectangle(androidx.compose.ui.geometry.Rect.Zero)
        val path = morph.toPath(p.coerceIn(0f, 1f))
        val bounds = path.getBounds()
        if (bounds.width <= 0f || bounds.height <= 0f || bounds.width.isNaN() || bounds.height.isNaN()) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect.Zero)
        }
        val scaleX = size.width / bounds.width
        val scaleY = size.height / bounds.height
        if (scaleX.isNaN() || scaleY.isNaN() || scaleX.isInfinite() || scaleY.isInfinite()) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect.Zero)
        }
        val matrix = Matrix()
        matrix.scale(scaleX, scaleY)
        matrix.translate(-bounds.left, -bounds.top)
        path.transform(matrix)
        return Outline.Generic(path)
    }
}

/** Creates a [Morph] between two polygons. Non-composable factory. */
fun formaMorph(start: RoundedPolygon, end: RoundedPolygon): Morph = Morph(start, end)

/** Remembers a [Morph] keyed on [start] and [end]. */
@Composable
fun rememberFormaMorph(start: RoundedPolygon, end: RoundedPolygon): Morph =
    remember(start, end) { Morph(start, end) }

/** Remembers a [FormaMorphShape] that animates between [start] and [end] at the given [progress]. */
@Composable
fun rememberFormaMorphShape(
    start: RoundedPolygon,
    end: RoundedPolygon,
    progress: () -> Float
): Shape {
    val morph = rememberFormaMorph(start, end)
    val currentProgress = rememberUpdatedState(progress)
    return remember(morph) { FormaMorphShape(morph) { currentProgress.value.invoke() } }
}
