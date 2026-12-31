/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaSpacing
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaFabPosition
import net.meekorah.forma.component.FormaFloatingActionButton
import net.meekorah.forma.component.FormaFullScreenLoadingIndicator
import net.meekorah.forma.component.FormaIcon
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaNavigationBar
import net.meekorah.forma.component.FormaNavigationBarItem
import net.meekorah.forma.component.FormaScaffold
import net.meekorah.forma.component.FormaSnackbarHost
import net.meekorah.forma.component.FormaSurface
import net.meekorah.forma.component.rememberFormaSnackbarHostState
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTopAppBar
import net.meekorah.forma.component.FormaTopBarIconButton
import net.meekorah.forma.screen.FormaDetailScreen
import net.meekorah.forma.screen.FormaListScreen

/** Full-screen examples of the Forma screen templates, opened from the catalog. */
internal enum class DemoScreen { List, ListCustomBar, Detail, Scaffold, Loading, Contacts, Checks }

private const val ListItemCount = 40

/** Size of the contact list used by the scroll benchmark. */
internal const val ContactCount = 1000
private val ContactFirstNames = listOf("Alice", "Bob", "Charlie", "Diana", "Eve", "Frank", "Grace", "Hugo", "Iris", "Jonas")
private val ContactLastNames = listOf("Johnson", "Smith", "Brown", "Prince", "Adams", "Miller", "Lee", "Weber", "Rossi", "Novak")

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
        item {
            GroupRow {
                FormaActionButton(onClick = { onOpen(DemoScreen.Contacts) }, text = stringResource(R.string.screen_contacts), style = FormaActionButtonStyle.Tonal)
                FormaActionButton(onClick = { onOpen(DemoScreen.Scaffold) }, text = stringResource(R.string.screen_scaffold), style = FormaActionButtonStyle.Tonal)
                FormaActionButton(onClick = { onOpen(DemoScreen.Loading) }, text = stringResource(R.string.screen_loading), style = FormaActionButtonStyle.Tonal)
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = { onOpen(DemoScreen.Checks) }, text = stringResource(R.string.screen_checks), style = FormaActionButtonStyle.Tonal)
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
                            FormaText(text = stringResource(R.string.screen_custom_title), style = FormaDesign.textStyles.titleLarge)
                            FormaSurface(
                                shape = FormaDesign.shapeSet.extraLarge,
                                color = FormaDesign.colors.primaryContainer
                            ) {
                                FormaText(
                                    text = stringResource(R.string.screen_custom_count, ListItemCount),
                                    style = FormaDesign.textStyles.labelSmall,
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

        DemoScreen.Scaffold -> ScaffoldDemo(onClose)

        DemoScreen.Contacts -> FormaListScreen(
            title = stringResource(R.string.screen_contacts),
            onNavigateBack = onClose
        ) {
            // A long list with avatars: the scenario of the scroll benchmark.
            items(ContactCount) { index ->
                val name = ContactFirstNames[index % ContactFirstNames.size] + " " + ContactLastNames[(index / ContactFirstNames.size) % ContactLastNames.size]
                FormaListItem(
                    headline = name,
                    supporting = stringResource(R.string.screen_contacts_number, index + 1),
                    avatarName = name,
                    onClick = {}
                )
            }
        }

        DemoScreen.Checks -> FormaListScreen(
            title = stringResource(R.string.screen_checks),
            onNavigateBack = onClose
        ) {
            checksItems()
        }

        DemoScreen.Loading -> FormaScaffold(
            topBar = {
                FormaTopAppBar(
                    titleContent = { FormaText(text = stringResource(R.string.screen_loading), style = FormaDesign.textStyles.titleLarge) },
                    onBack = onClose
                )
            }
        ) { padding ->
            FormaFullScreenLoadingIndicator(modifier = Modifier.padding(padding))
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

/** [FormaScaffold] with a switchable FAB position and a snackbar shown through the `snackbarHost` slot. */
@Composable
private fun ScaffoldDemo(onClose: () -> Unit) {
    var position by remember { mutableStateOf(FormaFabPosition.End) }
    val hostState = rememberFormaSnackbarHostState()
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.snackbar_message)
    val positions = listOf(
        FormaFabPosition.Start to R.string.scaffold_fab_start,
        FormaFabPosition.Center to R.string.scaffold_fab_center,
        FormaFabPosition.End to R.string.scaffold_fab_end,
        FormaFabPosition.EndOverlay to R.string.scaffold_fab_end_overlay
    )

    FormaScaffold(
        topBar = {
            FormaTopAppBar(
                titleContent = { FormaText(text = stringResource(R.string.screen_scaffold), style = FormaDesign.textStyles.titleLarge) },
                onBack = onClose
            )
        },
        bottomBar = {
            FormaNavigationBar {
                FormaNavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { FormaIcon(imageVector = Icons.Outlined.Search, contentDescription = null) },
                    label = { FormaText(text = stringResource(R.string.nav_search)) }
                )
            }
        },
        floatingActionButton = {
            FormaFloatingActionButton(onClick = { scope.launch { hostState.showSnackbar(message) } }) {
                FormaIcon(imageVector = Icons.Outlined.Add, contentDescription = stringResource(R.string.btn_add))
            }
        },
        fabPosition = position,
        snackbarHost = { FormaSnackbarHost(hostState = hostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = FormaSpacing.horizontalPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormaText(text = stringResource(R.string.scaffold_fab_position), style = FormaDesign.textStyles.titleMedium)
            positions.forEach { (value, label) ->
                FormaActionButton(
                    onClick = { position = value },
                    text = stringResource(label),
                    style = if (value == position) FormaActionButtonStyle.Filled else FormaActionButtonStyle.Tonal
                )
            }
            FormaActionButton(
                onClick = { scope.launch { hostState.showSnackbar(message) } },
                text = stringResource(R.string.scaffold_show_snackbar),
                style = FormaActionButtonStyle.Outlined
            )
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
