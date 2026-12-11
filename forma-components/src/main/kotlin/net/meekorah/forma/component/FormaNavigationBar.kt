/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Forma-styled bottom navigation bar with semantic Material 3 color defaults.
 * Uses [surfaceContainer][androidx.compose.material3.ColorScheme.surfaceContainer]
 * as the bar background and derives item colors from the current
 * [MaterialTheme.colorScheme].
 *
 * @param modifier Modifier applied to the navigation bar.
 * @param containerColor Background color override.
 * @param contentColor Default content color for items.
 * @param content Row content, typically [FormaNavigationBarItem] calls.
 */
@Composable
fun FormaNavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable RowScope.() -> Unit
) {
    NavigationBar(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content
    )
}

/**
 * Forma-styled navigation bar item with pre-configured M3 color semantics.
 *
 * @param selected Whether this item is currently active.
 * @param onClick Callback when tapped.
 * @param icon Composable rendering the item icon (typically [Icon]).
 * @param label Optional composable for the text label beneath the icon.
 * @param enabled Whether the item is interactive.
 * @param alwaysShowLabel If `false`, label is only visible when selected.
 */
@Composable
fun RowScope.FormaNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    alwaysShowLabel: Boolean = true
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        modifier = modifier,
        label = label,
        enabled = enabled,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}
