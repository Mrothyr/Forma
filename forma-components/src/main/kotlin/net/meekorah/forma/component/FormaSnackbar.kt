/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.shape.formaCornerShape

/** How long a snackbar stays visible. */
enum class FormaSnackbarDuration {
    /** Shown briefly. */
    Short,

    /** Shown for a longer time. */
    Long,

    /** Stays until it is dismissed or replaced. */
    Indefinite
}

/** How a snackbar ended. */
enum class FormaSnackbarResult {
    /** Dismissed by timeout, swipe or by the next snackbar. */
    Dismissed,

    /** The user pressed the action. */
    ActionPerformed
}

/**
 * State of a [FormaSnackbarHost]: queues snackbars and reports how each one ended.
 * Hides the Material host state from the public API; create it with [rememberFormaSnackbarHostState].
 */
class FormaSnackbarHostState internal constructor(internal val state: SnackbarHostState) {

    /** Creates an empty host state. */
    constructor() : this(SnackbarHostState())

    /**
     * Shows a snackbar and suspends until it ended.
     *
     * @param message Text of the snackbar.
     * @param actionLabel Label of the optional action button.
     * @param withDismissAction Whether a close button is shown.
     * @param duration How long the snackbar stays; with an action the default is [FormaSnackbarDuration.Indefinite].
     * @return How the snackbar ended.
     */
    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: FormaSnackbarDuration =
            if (actionLabel == null) FormaSnackbarDuration.Short else FormaSnackbarDuration.Indefinite
    ): FormaSnackbarResult {
        val materialDuration = when (duration) {
            FormaSnackbarDuration.Short -> SnackbarDuration.Short
            FormaSnackbarDuration.Long -> SnackbarDuration.Long
            FormaSnackbarDuration.Indefinite -> SnackbarDuration.Indefinite
        }
        return when (state.showSnackbar(message, actionLabel, withDismissAction, materialDuration)) {
            SnackbarResult.ActionPerformed -> FormaSnackbarResult.ActionPerformed
            SnackbarResult.Dismissed -> FormaSnackbarResult.Dismissed
        }
    }
}

/** Remembers a [FormaSnackbarHostState]. */
@Composable
fun rememberFormaSnackbarHostState(): FormaSnackbarHostState = remember { FormaSnackbarHostState() }

/**
 * Host that displays the snackbars queued on [hostState] in Forma colors and with roundness-scaled corners.
 * Place it in the `snackbarHost` slot of [FormaScaffold].
 *
 * @param hostState State that queues the snackbars.
 * @param modifier Modifier applied to the host.
 */
@Composable
fun FormaSnackbarHost(
    hostState: FormaSnackbarHostState,
    modifier: Modifier = Modifier
) {
    val shape = formaCornerShape(SnackbarBaseCorner, LocalCardRoundness.current)
    SnackbarHost(hostState = hostState.state, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            shape = shape,
            containerColor = FormaDesign.colorScheme.inverseSurface,
            contentColor = FormaDesign.colorScheme.inverseOnSurface,
            actionColor = FormaDesign.colorScheme.inversePrimary,
            dismissActionContentColor = FormaDesign.colorScheme.inverseOnSurface
        )
    }
}

private const val SnackbarBaseCorner = 12
