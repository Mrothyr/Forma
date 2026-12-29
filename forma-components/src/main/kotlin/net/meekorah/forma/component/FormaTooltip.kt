/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.meekorah.forma.FormaDesign

/**
 * Shows a short text label next to [content] on long press (touch) or hover (pointer).
 *
 * Meant for icon-only controls; the text should name the action and is also exposed to accessibility services.
 *
 * @param text Text of the tooltip.
 * @param modifier Modifier applied to the anchor.
 * @param content The element the tooltip belongs to.
 */
@Composable
fun FormaTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = FormaDesign.colorScheme.inverseSurface,
                contentColor = FormaDesign.colorScheme.inverseOnSurface
            ) {
                FormaText(text = text, style = FormaDesign.typography.bodySmall)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier,
        content = content
    )
}
