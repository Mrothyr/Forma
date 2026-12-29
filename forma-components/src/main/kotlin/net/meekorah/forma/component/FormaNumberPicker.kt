/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.components.R

/** Selection dialog specialized for picking a phone number from a list. Wraps [FormaSelectionDialog]. */
@Composable
fun FormaNumberPickerDialog(
    numbers: List<String>,
    onDismissRequest: () -> Unit,
    onNumberSelected: (String) -> Unit,
    title: String = stringResource(R.string.forma_select_number),
    icon: ImageVector = Icons.Default.Phone,
    numberIcon: (String) -> ImageVector = { icon },
    numberSupporting: ((String) -> String)? = null,
    isSelected: (String) -> Boolean = { false },
    blurEnabled: Boolean = false,
    transitionTimeScale: Float = 1.0f
) {
    FormaSelectionDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        items = numbers,
        itemLabel = { it },
        onItemSelected = onNumberSelected,
        itemSupporting = numberSupporting,
        icon = icon,
        itemIcon = numberIcon,
        isSelected = isSelected,
        blurEnabled = blurEnabled,
        transitionTimeScale = transitionTimeScale
    )
}
