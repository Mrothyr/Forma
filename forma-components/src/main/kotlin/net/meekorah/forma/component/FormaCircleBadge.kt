/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.LocalFormaOverlayMode

/**
 * Circular badge surface with centered content.
 *
 * Common pattern for icon badges, avatar placeholders, and index circles.
 * Wraps content in a centered [Box] inside a [CircleShape] [Surface].
 */
@Composable
fun FormaCircleBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    content: @Composable () -> Unit
) {
    val isOverlay = LocalFormaOverlayMode.current
    val resolvedColor = when {
        color != Color.Unspecified -> color
        isOverlay -> Color.White.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val resolvedContentColor = when {
        contentColor != Color.Unspecified -> contentColor
        isOverlay -> Color.White
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier.then(Modifier.size(size)),
        shape = CircleShape,
        color = resolvedColor,
        contentColor = resolvedContentColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
