/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.shape

import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape

/**
 * The shape scale of the current Forma theme, scaled by the roundness setting, without exposing the
 * Material [Shapes] type. Read it with `FormaDesign.shapeSet`.
 */
@Immutable
data class FormaShapeSet(
    val extraSmall: Shape,
    val small: Shape,
    val medium: Shape,
    val large: Shape,
    val largeIncreased: Shape,
    val extraLarge: Shape,
    val extraLargeIncreased: Shape,
    val extraExtraLarge: Shape
)

/** Maps Material shapes to the Forma shape scale. */
internal fun Shapes.toFormaShapeSet(): FormaShapeSet = FormaShapeSet(
    extraSmall = extraSmall,
    small = small,
    medium = medium,
    large = large,
    largeIncreased = largeIncreased,
    extraLarge = extraLarge,
    extraLargeIncreased = extraLargeIncreased,
    extraExtraLarge = extraExtraLarge
)
