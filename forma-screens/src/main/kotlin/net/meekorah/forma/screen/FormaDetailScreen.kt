/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.meekorah.forma.FormaSpacing
import net.meekorah.forma.component.FormaMenuTopAppBar

/**
 * Semantic detail screen template.
 *
 * For detail screens with a header + grouped sections.
 * Spacing is driven by [FormaSpacing].
 *
 * @param topBar Custom top bar replacing the default bar built from [title], [onNavigateBack]
 *   and [topBarActions], which are then ignored.
 */
@Composable
fun FormaDetailScreen(
    title: String,
    onNavigateBack: () -> Unit,
    topBarActions: (@Composable RowScope.() -> Unit)? = null,
    fab: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    Scaffold(
        topBar = {
            if (topBar != null) {
                topBar()
            } else {
                FormaMenuTopAppBar(
                    text = title,
                    onBackClick = onNavigateBack,
                    actions = topBarActions ?: {}
                )
            }
        },
        floatingActionButton = { fab?.invoke() },
        containerColor = FormaDesign.colorScheme.surface,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Box(Modifier.padding(padding)) {
            LazyColumn(
                state = rememberLazyListState(),
                contentPadding = FormaSpacing.listContentPadding(),
                verticalArrangement = Arrangement.spacedBy(FormaSpacing.sectionGap())
            ) {
                content()
            }
        }
    }
}
