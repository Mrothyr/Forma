/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Surface item within a grouped list, using [formaGroupedItemShape] for
 * rounded top/bottom corners based on position.
 *
 * Default container color is [surfaceContainerLow][FormaDesign.colorScheme],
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
    val resolvedColor = formaContainerColor(color, FormaDesign.colorScheme.surfaceContainerLow)

    Surface(
        modifier = modifier.then(Modifier.fillMaxWidth()),
        shape = formaGroupedItemShape(index, total),
        color = resolvedColor,
        content = content
    )
}
