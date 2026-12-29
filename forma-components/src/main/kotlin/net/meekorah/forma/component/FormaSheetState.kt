/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * State of a [FormaBottomSheet]. Hides the Material [SheetState] from the public API; create it with
 * [rememberFormaSheetState].
 */
class FormaSheetState internal constructor(internal val state: SheetState) {

    /** Whether the sheet is currently visible (partially or fully expanded). */
    val isVisible: Boolean get() = state.isVisible

    /** Shows the sheet, animated. Suspends until the animation ended. */
    suspend fun show() = state.show()

    /** Hides the sheet, animated. Suspends until the animation ended; remove the sheet afterwards. */
    suspend fun hide() = state.hide()
}

/**
 * Remembers a [FormaSheetState].
 *
 * @param skipPartiallyExpanded Whether the sheet skips the half-expanded position and opens fully.
 */
@Composable
fun rememberFormaSheetState(skipPartiallyExpanded: Boolean = false): FormaSheetState {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
    return remember(state) { FormaSheetState(state) }
}
