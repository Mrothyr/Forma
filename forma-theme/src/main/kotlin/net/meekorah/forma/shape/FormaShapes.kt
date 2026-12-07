/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Base corner-radius constants and roundness presets for Forma shapes.
 *
 * The [DefaultRoundness] value (28 dp) is the reference point. User-selected
 * roundness is scaled relative to this via [formaRoundnessScale].
 */
object FormaShapeDefaults {
    const val DefaultRoundness: Int = 28
    val RoundnessOptions: List<Int> = listOf(32, 28, 20, 12, 5)

    const val BaseExtraSmall: Int = 4
    const val BaseSmall: Int = 8
    const val BaseMedium: Int = 12
    const val BaseLarge: Int = 16
    const val BaseLargeIncreased: Int = 20
    const val BaseExtraLarge: Int = 28
    const val BaseExtraLargeIncreased: Int = 32
    const val BaseExtraExtraLarge: Int = 48

    val None: Shape = RectangleShape
    val Full: Shape = CircleShape
}

/** Returns a scale factor relative to [FormaShapeDefaults.DefaultRoundness]. */
fun formaRoundnessScale(roundness: Int): Float =
    roundness.coerceIn(5, FormaShapeDefaults.BaseExtraExtraLarge) /
        FormaShapeDefaults.DefaultRoundness.toFloat()

/** Scales a base corner radius by the user's [roundness] setting and returns [Dp]. */
fun formaCornerDp(baseDp: Int, roundness: Int): Dp =
    (baseDp * formaRoundnessScale(roundness)).coerceAtLeast(1f).dp

fun formaCornerShape(baseDp: Int, roundness: Int): CornerBasedShape =
    RoundedCornerShape(formaCornerDp(baseDp, roundness))

/** Builds a complete Material 3 [Shapes] set scaled to the user's [roundness] setting. */
fun formaShapes(roundness: Int = FormaShapeDefaults.DefaultRoundness): Shapes {
    val scale = formaRoundnessScale(roundness)
    fun corner(baseDp: Int): CornerBasedShape {
        val cornerDp = (baseDp * scale).coerceAtLeast(1f).dp
        return RoundedCornerShape(cornerDp)
    }
    return Shapes(
        extraSmall = corner(FormaShapeDefaults.BaseExtraSmall),
        small = corner(FormaShapeDefaults.BaseSmall),
        medium = corner(FormaShapeDefaults.BaseMedium),
        large = corner(FormaShapeDefaults.BaseLarge),
        extraLarge = corner(FormaShapeDefaults.BaseExtraLarge)
    ).copy(
        largeIncreased = corner(FormaShapeDefaults.BaseLargeIncreased),
        extraLargeIncreased = corner(FormaShapeDefaults.BaseExtraLargeIncreased),
        extraExtraLarge = corner(FormaShapeDefaults.BaseExtraExtraLarge)
    )
}
