/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import net.meekorah.forma.FormaDesign
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Forma-styled [Scaffold] with themed container color.
 *
 * Uses [FormaDesign.colorScheme.surface] as default container color,
 * matching the Forma visual language for screen backgrounds.
 *
 * @param snackbarHostState Material host state; shown with the default Material snackbar host.
 *   Prefer [snackbarHost] with a [FormaSnackbarHost].
 * @param contentWindowInsets Insets handed to the content; the Material default when `null`.
 * @param snackbarHost Snackbar slot, typically `{ FormaSnackbarHost(state) }`. Takes precedence over [snackbarHostState].
 */
@Composable
fun FormaScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    contentWindowInsets: WindowInsets? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost ?: {
            if (snackbarHostState != null) SnackbarHost(snackbarHostState)
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = FormaDesign.colorScheme.surface,
        contentWindowInsets = contentWindowInsets ?: ScaffoldDefaults.contentWindowInsets,
        content = content
    )
}
