/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaOverlayMode
import net.meekorah.forma.shape.formaCornerDp

/**
 * Forma-styled [Surface] with corner radius scaled by [LocalCardRoundness].
 *
 * In [overlay mode][LocalFormaOverlayMode], defaults to semi-transparent white
 * container with white content color.
 *
 * @param baseCornerDp The design-time corner radius before roundness scaling.
 */
@Composable
fun FormaSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    baseCornerDp: Int = 16,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val roundness = LocalCardRoundness.current
    val resolvedShape = shape ?: RoundedCornerShape(formaCornerDp(baseCornerDp, roundness))
    val resolvedColor = formaContainerColor(color, FormaDesign.colorScheme.surfaceContainer)
    val resolvedContentColor = formaContentColor(contentColor, FormaDesign.colorScheme.onSurface)

    Surface(
        modifier = modifier,
        shape = resolvedShape,
        color = resolvedColor,
        contentColor = resolvedContentColor,
        border = border,
        content = content
    )
}

/**
 * Clickable variant of [FormaSurface].
 */
@Composable
fun FormaSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    baseCornerDp: Int = 16,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val roundness = LocalCardRoundness.current
    val resolvedShape = shape ?: RoundedCornerShape(formaCornerDp(baseCornerDp, roundness))
    val resolvedColor = formaContainerColor(color, FormaDesign.colorScheme.surfaceContainer)
    val resolvedContentColor = formaContentColor(contentColor, FormaDesign.colorScheme.onSurface)

    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = resolvedShape,
        color = resolvedColor,
        contentColor = resolvedContentColor,
        border = border,
        content = content
    )
}

private const val OverlayContainerAlpha = 0.1f

/**
 * Container color: an explicit [color] wins; in overlay mode a translucent white; otherwise [default].
 * Shared by the surface-like components so the overlay look is defined in one place.
 */
@Composable
internal fun formaContainerColor(color: Color, default: Color): Color = when {
    color != Color.Unspecified -> color
    LocalFormaOverlayMode.current -> Color.White.copy(alpha = OverlayContainerAlpha)
    else -> default
}

/** Content color counterpart of [formaContainerColor]: explicit, white in overlay mode, else [default]. */
@Composable
internal fun formaContentColor(contentColor: Color, default: Color): Color = when {
    contentColor != Color.Unspecified -> contentColor
    LocalFormaOverlayMode.current -> Color.White
    else -> default
}
