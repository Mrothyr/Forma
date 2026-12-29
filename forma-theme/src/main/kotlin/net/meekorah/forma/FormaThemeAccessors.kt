/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import net.meekorah.forma.color.FormaColors
import net.meekorah.forma.shape.FormaShapeSet
import net.meekorah.forma.typography.FormaTextStyles

/**
 * Forma design-system accessors, mirroring [MaterialTheme]'s API.
 *
 * Usage: `FormaDesign.colorScheme`, `FormaDesign.typography`, `FormaDesign.shapes`.
 * Delegates to [MaterialTheme] under the hood — the values are set by [FormaTheme].
 */
object FormaDesign {
    /** Current color scheme. */
    val colorScheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    /** Current typography. */
    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    /** Current shapes. */
    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes

    /** Color roles of the current theme as Forma type (no Material types). */
    val colors: FormaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFormaColors.current

    /** Text styles of the current theme as Forma type (no Material types). */
    val textStyles: FormaTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalFormaTextStyles.current

    /** Shape scale of the current theme as Forma type (no Material types). */
    val shapeSet: FormaShapeSet
        @Composable
        @ReadOnlyComposable
        get() = LocalFormaShapeSet.current
}
