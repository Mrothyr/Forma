/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Forma-styled [Scaffold] with themed container color.
 *
 * Uses [MaterialTheme.colorScheme.surface] as default container color,
 * matching the Forma visual language for screen backgrounds.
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
    content: @Composable (PaddingValues) -> Unit
) {
    val scaffoldArgs: @Composable () -> Unit = {
        // Composed inside to access theme
    }

    if (contentWindowInsets != null) {
        Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHostState?.let { { SnackbarHost(it) } } ?: {},
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = contentWindowInsets,
            content = content
        )
    } else {
        Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHostState?.let { { SnackbarHost(it) } } ?: {},
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = MaterialTheme.colorScheme.surface,
            content = content
        )
    }
}
