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
 * @param floatingActionButtonPosition Material FAB position; prefer [fabPosition], which takes precedence.
 * @param fabPosition Where the floating action button is placed.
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
    fabPosition: FormaFabPosition? = null,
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
        floatingActionButtonPosition = fabPosition?.toMaterial() ?: floatingActionButtonPosition,
        containerColor = FormaDesign.colorScheme.surface,
        contentWindowInsets = contentWindowInsets ?: ScaffoldDefaults.contentWindowInsets,
        content = content
    )
}

/** Position of the floating action button in a [FormaScaffold]. */
enum class FormaFabPosition {
    /** At the start edge. */
    Start,

    /** Centered. */
    Center,

    /** At the end edge. */
    End,

    /** At the end edge, overlapping the bottom bar. */
    EndOverlay
}

private fun FormaFabPosition.toMaterial(): FabPosition = when (this) {
    FormaFabPosition.Start -> FabPosition.Start
    FormaFabPosition.Center -> FabPosition.Center
    FormaFabPosition.End -> FabPosition.End
    FormaFabPosition.EndOverlay -> FabPosition.EndOverlay
}
