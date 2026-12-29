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
    /** Reference corner radius in dp; roundness settings are scaled relative to it. */
    const val DefaultRoundness: Int = 28
    /** Roundness values offered to users, in dp. */
    val RoundnessOptions: List<Int> = listOf(32, 28, 20, 12, 5)

    /** Base corner radius in dp of the `ExtraSmall` shape size, before roundness scaling. */
    const val BaseExtraSmall: Int = 4
    /** Base corner radius in dp of the `Small` shape size, before roundness scaling. */
    const val BaseSmall: Int = 8
    /** Base corner radius in dp of the `Medium` shape size, before roundness scaling. */
    const val BaseMedium: Int = 12
    /** Base corner radius in dp of the `Large` shape size, before roundness scaling. */
    const val BaseLarge: Int = 16
    /** Base corner radius in dp of the `LargeIncreased` shape size, before roundness scaling. */
    const val BaseLargeIncreased: Int = 20
    /** Base corner radius in dp of the `ExtraLarge` shape size, before roundness scaling. */
    const val BaseExtraLarge: Int = 28
    /** Base corner radius in dp of the `ExtraLargeIncreased` shape size, before roundness scaling. */
    const val BaseExtraLargeIncreased: Int = 32
    /** Base corner radius in dp of the `ExtraExtraLarge` shape size, before roundness scaling. */
    const val BaseExtraExtraLarge: Int = 48

    /** Rectangular shape without rounding. */
    val None: Shape = RectangleShape
    /** Fully rounded (circle/pill) shape. */
    val Full: Shape = CircleShape
}

/** Returns a scale factor relative to [FormaShapeDefaults.DefaultRoundness]. */
fun formaRoundnessScale(roundness: Int): Float =
    roundness.coerceIn(5, FormaShapeDefaults.BaseExtraExtraLarge) /
        FormaShapeDefaults.DefaultRoundness.toFloat()

/** Scales a base corner radius by the user's [roundness] setting and returns [Dp]. */
fun formaCornerDp(baseDp: Int, roundness: Int): Dp =
    (baseDp * formaRoundnessScale(roundness)).coerceAtLeast(1f).dp

/** Scales a base corner radius by the user's [roundness] setting and returns a rounded shape. */
fun formaCornerShape(baseDp: Int, roundness: Int): CornerBasedShape =
    RoundedCornerShape(formaCornerDp(baseDp, roundness))

/** Builds a complete Material 3 [Shapes] set scaled to the user's [roundness] setting. */
fun formaShapes(roundness: Int = FormaShapeDefaults.DefaultRoundness): Shapes {
    fun corner(baseDp: Int): CornerBasedShape = formaCornerShape(baseDp, roundness)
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
