/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaFloatingActionButton
import net.meekorah.forma.component.FormaIcon
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaSurface
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTopAppBar
import net.meekorah.forma.component.FormaTopBarIconButton
import net.meekorah.forma.screen.FormaDetailScreen
import net.meekorah.forma.screen.FormaListScreen

/** Full-screen examples of the Forma screen templates, opened from the catalog. */
internal enum class DemoScreen { List, ListCustomBar, Detail }

private const val ListItemCount = 40

@Composable
internal fun ScreensSection(onOpen: (DemoScreen) -> Unit) {
    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaActionButton(onClick = { onOpen(DemoScreen.List) }, text = stringResource(R.string.screen_list), style = FormaActionButtonStyle.Tonal)
                FormaActionButton(onClick = { onOpen(DemoScreen.Detail) }, text = stringResource(R.string.screen_detail), style = FormaActionButtonStyle.Tonal)
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = { onOpen(DemoScreen.ListCustomBar) }, text = stringResource(R.string.screen_custom_bar), style = FormaActionButtonStyle.Tonal)
            }
        }
    }
}

@Composable
internal fun DemoScreenHost(screen: DemoScreen, onClose: () -> Unit) {
    when (screen) {
        DemoScreen.List -> FormaListScreen(
            title = stringResource(R.string.screen_list),
            onNavigateBack = onClose,
            topBarActions = {
                FormaTopBarIconButton(
                    onClick = {},
                    icon = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search)
                )
            },
            fab = {
                FormaFloatingActionButton(onClick = {}) {
                    FormaIcon(imageVector = Icons.Outlined.Add, contentDescription = stringResource(R.string.btn_add))
                }
            }
        ) {
            demoItems()
        }

        DemoScreen.ListCustomBar -> FormaListScreen(
            title = "",
            topBar = {
                FormaTopAppBar(
                    titleContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FormaText(text = stringResource(R.string.screen_custom_title), style = FormaDesign.typography.titleLarge)
                            FormaSurface(
                                shape = FormaDesign.shapes.extraLarge,
                                color = FormaDesign.colorScheme.primaryContainer
                            ) {
                                FormaText(
                                    text = stringResource(R.string.screen_custom_count, ListItemCount),
                                    style = FormaDesign.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    onBack = onClose
                )
            }
        ) {
            demoItems()
        }

        DemoScreen.Detail -> FormaDetailScreen(
            title = stringResource(R.string.screen_detail),
            onNavigateBack = onClose
        ) {
            item {
                FormaExpressiveGroup(title = stringResource(R.string.group_title)) {
                    item { FormaListItem(headline = stringResource(R.string.group_first), onClick = {}) }
                    item { FormaListItem(headline = stringResource(R.string.group_second), onClick = {}) }
                }
            }
            item {
                FormaExpressiveGroup(title = stringResource(R.string.card_settings)) {
                    item { FormaListItem(headline = stringResource(R.string.group_third), onClick = {}) }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.demoItems() {
    items(ListItemCount) { index ->
        FormaListItem(
            headline = "${stringResource(R.string.screen_list_item)} ${index + 1}",
            onClick = {}
        )
    }
}
