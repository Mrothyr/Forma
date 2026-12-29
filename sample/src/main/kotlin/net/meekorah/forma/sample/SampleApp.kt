/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.component.FormaScaffold
import net.meekorah.forma.component.FormaTab
import net.meekorah.forma.component.FormaTabRow
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTopAppBar
import net.meekorah.forma.component.rememberFormaPinnedScrollBehavior

private enum class SampleTab(@StringRes val titleRes: Int) {
    Theme(R.string.tab_theme),
    Catalog(R.string.tab_catalog)
}

@Composable
fun SampleApp(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    val tabs = SampleTab.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val scrollBehavior = rememberFormaPinnedScrollBehavior()

    FormaScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                FormaTopAppBar(
                    titleContent = {
                        FormaText(
                            text = stringResource(R.string.app_name),
                            style = FormaDesign.typography.titleLarge
                        )
                    },
                    behavior = scrollBehavior
                )
                FormaTabRow(selectedTabIndex = pagerState.currentPage) {
                    tabs.forEachIndexed { index, tab ->
                        FormaTab(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = { FormaText(text = stringResource(tab.titleRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (tabs[page]) {
                SampleTab.Theme -> ThemeTab(state = state, onEvent = onEvent)
                SampleTab.Catalog -> CatalogTab()
            }
        }
    }
}
