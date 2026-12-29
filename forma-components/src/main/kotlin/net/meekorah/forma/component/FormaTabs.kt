/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.meekorah.forma.FormaDesign

/**
 * Row of [FormaTab]s with an indicator under the selected one, in Forma colors.
 *
 * @param selectedTabIndex Index of the selected tab.
 * @param modifier Modifier applied to the row.
 * @param content The [FormaTab]s; the tabs share the available width.
 */
@Composable
fun FormaTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    PrimaryTabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier,
        containerColor = FormaDesign.colorScheme.surface,
        contentColor = FormaDesign.colorScheme.primary,
        tabs = content
    )
}

/**
 * Tab inside a [FormaTabRow].
 *
 * @param selected Whether this tab is selected.
 * @param onClick Called when the tab is clicked.
 * @param modifier Modifier applied to the tab.
 * @param enabled Whether the tab can be clicked.
 * @param text Label of the tab.
 * @param icon Icon of the tab; shown above the label.
 */
@Composable
fun FormaTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null
) {
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        text = text,
        icon = icon,
        selectedContentColor = FormaDesign.colorScheme.primary,
        unselectedContentColor = FormaDesign.colorScheme.onSurfaceVariant
    )
}
