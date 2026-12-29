/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.TextButton
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaSpacing

/**
 * Standardized empty / error state placeholder.
 *
 * Shows a large icon, a title, an optional description, and an optional
 * action button. Designed to be placed inside a list or as full-screen content.
 */
@Composable
fun FormaEmptyState(
    icon: ImageVector,
    title: String,
    message: String? = null,
    action: FormaDialogAction? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(FormaSpacing.emptyStatePadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FormaIcon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = FormaDesign.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        FormaText(
            text = title,
            style = FormaDesign.typography.titleMedium,
            color = FormaDesign.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (message != null) {
            Spacer(modifier = Modifier.height(8.dp))
            FormaText(
                text = message,
                style = FormaDesign.typography.bodyMedium,
                color = FormaDesign.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (action != null) {
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = action.onClick) {
                FormaText(text = action.label)
            }
        }
    }
}
