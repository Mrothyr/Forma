/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.components.R
import androidx.compose.material3.minimumInteractiveComponentSize

/**
 * Top app bar with a rounded back button, bold title, and optional trailing actions.
 *
 * @param scrollBehavior Material scroll behavior; prefer [behavior], which takes precedence.
 * @param behavior Scroll behavior created with [rememberFormaPinnedScrollBehavior] or
 *   [rememberFormaEnterAlwaysScrollBehavior].
 */
@Composable
fun FormaMenuTopAppBar(
    text: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    backContentDescription: String = stringResource(R.string.forma_back),
    scrollBehavior: TopAppBarScrollBehavior? = null,
    behavior: FormaScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    FormaTopAppBar(
        titleContent = {
            FormaText(
                text = text,
                fontWeight = FontWeight.Bold,
                style = FormaDesign.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp)
            )
        },
        onBack = onBackClick,
        modifier = modifier,
        backContentDescription = backContentDescription,
        scrollBehavior = scrollBehavior,
        behavior = behavior,
        actions = actions
    )
}

/**
 * Forma-styled top app bar with themed colors, optional rounded back button,
 * and custom title content.
 *
 * @param scrollBehavior Material scroll behavior; prefer [behavior], which takes precedence.
 * @param behavior Scroll behavior created with [rememberFormaPinnedScrollBehavior] or
 *   [rememberFormaEnterAlwaysScrollBehavior].
 */
@Composable
fun FormaTopAppBar(
    titleContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = stringResource(R.string.forma_back),
    scrollBehavior: TopAppBarScrollBehavior? = null,
    behavior: FormaScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = titleContent,
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    color = FormaDesign.colorScheme.surfaceContainerHigh,
                    contentColor = FormaDesign.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .minimumInteractiveComponentSize()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp)
                    ) {
                        FormaIcon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = backContentDescription,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = FormaDesign.colorScheme.surface,
            scrolledContainerColor = FormaDesign.colorScheme.surfaceContainer,
            navigationIconContentColor = FormaDesign.colorScheme.onSurface,
            titleContentColor = FormaDesign.colorScheme.onSurface,
            actionIconContentColor = FormaDesign.colorScheme.onSurfaceVariant
        ),
        scrollBehavior = behavior?.behavior ?: scrollBehavior
    )
}

/** Rounded icon button styled for use inside a top app bar's action slot. */
@Composable
fun FormaTopBarIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = FormaDesign.colorScheme.onSurface,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerHigh,
    enabled: Boolean = true
) {
    FormaWarnMissingDescription("FormaTopBarIconButton", contentDescription)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        contentColor = tint,
        modifier = modifier
            .padding(end = 8.dp)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp)
        ) {
            FormaIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
