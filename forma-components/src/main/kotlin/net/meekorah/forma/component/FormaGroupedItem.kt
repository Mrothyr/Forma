/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import net.meekorah.forma.LocalFormaOverlayMode

/**
 * Surface item within a grouped list, using [formaGroupedItemShape] for
 * rounded top/bottom corners based on position.
 *
 * Default container color is [surfaceContainerLow][MaterialTheme.colorScheme],
 * matching the Forma grouped-list visual language.
 */
@Composable
fun FormaGroupedItem(
    index: Int,
    total: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    content: @Composable () -> Unit
) {
    val isOverlay = LocalFormaOverlayMode.current
    val resolvedColor = when {
        color != Color.Unspecified -> color
        isOverlay -> Color.White.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = modifier.then(Modifier.fillMaxWidth()),
        shape = formaGroupedItemShape(index, total),
        color = resolvedColor,
        content = content
    )
}
