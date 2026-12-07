/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import net.meekorah.forma.FormaSpacing
import net.meekorah.forma.component.FormaMenuTopAppBar
import net.meekorah.forma.component.FormaScrollToTopButton

/**
 * Semantic list screen template.
 *
 * Encapsulates the Scaffold + TopBar + Content + FAB pattern
 * used by every list screen. Spacing is driven by [FormaSpacing].
 */
@Composable
fun FormaListScreen(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    fab: (@Composable () -> Unit)? = null,
    topBarActions: (@Composable RowScope.() -> Unit)? = null,
    filterBar: (@Composable () -> Unit)? = null,
    scrollToTop: Boolean = true,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit
) {
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Column {
                if (onNavigateBack != null) {
                    FormaMenuTopAppBar(
                        text = title,
                        onBackClick = onNavigateBack,
                        actions = topBarActions ?: {}
                    )
                }
                filterBar?.invoke()
            }
        },
        floatingActionButton = { fab?.invoke() },
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Box(Modifier.padding(padding)) {
            LazyColumn(
                state = listState,
                contentPadding = FormaSpacing.listContentPadding(),
                verticalArrangement = Arrangement.spacedBy(FormaSpacing.groupItemGap())
            ) {
                content()
            }
            if (scrollToTop) {
                FormaScrollToTopButton(
                    visible = listState.firstVisibleItemIndex > 5,
                    onClick = {
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                )
            }
        }
    }
}
