/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection

/**
 * Scroll behavior of a top app bar. Hides the Material [TopAppBarScrollBehavior] from the public API;
 * create it with [rememberFormaPinnedScrollBehavior] or [rememberFormaEnterAlwaysScrollBehavior], pass
 * it to the top bar and connect [nestedScrollConnection] to the scrolling content's parent:
 *
 * ```
 * val behavior = rememberFormaPinnedScrollBehavior()
 * FormaScaffold(
 *     modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
 *     topBar = { FormaTopAppBar(titleContent = { … }, behavior = behavior) }
 * ) { … }
 * ```
 */
class FormaScrollBehavior internal constructor(internal val behavior: TopAppBarScrollBehavior) {

    /** Connection that feeds scroll events of the content to the top bar. */
    val nestedScrollConnection: NestedScrollConnection get() = behavior.nestedScrollConnection
}

/** The bar stays in place; its container color changes once the content scrolls under it. */
@Composable
fun rememberFormaPinnedScrollBehavior(): FormaScrollBehavior =
    FormaScrollBehavior(TopAppBarDefaults.pinnedScrollBehavior())

/** The bar scrolls out of view with the content and returns as soon as the user scrolls back. */
@Composable
fun rememberFormaEnterAlwaysScrollBehavior(): FormaScrollBehavior =
    FormaScrollBehavior(TopAppBarDefaults.enterAlwaysScrollBehavior())
