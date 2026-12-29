/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import net.meekorah.forma.FormaDesign

/**
 * Forma-styled navigation rail for wide layouts (tablets, foldables, landscape); the vertical
 * counterpart of [FormaNavigationBar].
 *
 * @param modifier Modifier applied to the rail.
 * @param containerColor Background color override.
 * @param contentColor Default content color for items.
 * @param header Optional header above the items, e.g. a FAB or menu button.
 * @param content The [FormaNavigationRailItem]s.
 */
@Composable
fun FormaNavigationRail(
    modifier: Modifier = Modifier,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainer,
    contentColor: Color = FormaDesign.colorScheme.onSurface,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    NavigationRail(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        header = header,
        content = content
    )
}

/**
 * Item of a [FormaNavigationRail] with the same color semantics as [FormaNavigationBarItem].
 *
 * @param selected Whether this item is currently active.
 * @param onClick Called when the item is clicked.
 * @param icon Composable rendering the item icon.
 * @param modifier Modifier applied to the item.
 * @param label Optional label under the icon.
 * @param enabled Whether the item is interactive.
 * @param alwaysShowLabel If `false`, the label is only visible when selected.
 */
@Composable
fun FormaNavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    alwaysShowLabel: Boolean = true
) {
    NavigationRailItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        modifier = modifier,
        enabled = enabled,
        label = label,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = FormaDesign.colorScheme.onPrimaryContainer,
            selectedTextColor = FormaDesign.colorScheme.onSurface,
            indicatorColor = FormaDesign.colorScheme.primaryContainer,
            unselectedIconColor = FormaDesign.colorScheme.onSurfaceVariant,
            unselectedTextColor = FormaDesign.colorScheme.onSurfaceVariant
        )
    )
}
