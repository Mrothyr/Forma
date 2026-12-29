/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.forma.component.FormaSectionHeader
import net.meekorah.forma.FormaSpacing

/** Showcase of the Forma components, grouped by purpose. */
@Composable
fun CatalogTab() {
    var demoScreen by remember { mutableStateOf<DemoScreen?>(null) }
    BackHandler(enabled = demoScreen != null) { demoScreen = null }

    val screen = demoScreen
    if (screen != null) {
        DemoScreenHost(screen = screen, onClose = { demoScreen = null })
    } else {
        CatalogList(onOpenScreen = { demoScreen = it })
    }
}

/** One catalog section: a header with the given title and the composable content below it. */
internal class CatalogSection(@StringRes val title: Int, val content: @Composable (onOpenScreen: (DemoScreen) -> Unit) -> Unit)

/** All catalog sections in display order: inputs and buttons, lists and content, dialogs and screens. */
internal val CatalogSections = listOf(
    CatalogSection(R.string.cat_buttons) { ButtonsSection() },
    CatalogSection(R.string.cat_icon_buttons) { IconButtonsSection() },
    CatalogSection(R.string.cat_chips) { ChipsSection() },
    CatalogSection(R.string.cat_options) { OptionsSection() },
    CatalogSection(R.string.cat_toggles) { TogglesSection() },
    CatalogSection(R.string.cat_text_fields) { TextFieldsSection() },
    CatalogSection(R.string.cat_sliders) { SlidersSection() },
    CatalogSection(R.string.cat_list_items) { ListItemsSection() },
    CatalogSection(R.string.cat_disabled_items) { DisabledItemsSection() },
    CatalogSection(R.string.cat_avatars) { AvatarsSection() },
    CatalogSection(R.string.cat_groups) { GroupsSection() },
    CatalogSection(R.string.cat_cards) { CardsSection() },
    CatalogSection(R.string.cat_swipe) { SwipeSection() },
    CatalogSection(R.string.cat_dismiss) { DismissSection() },
    CatalogSection(R.string.cat_reorder) { ReorderSection() },
    CatalogSection(R.string.cat_alphabet) { AlphabetSection() },
    CatalogSection(R.string.cat_empty_state) { EmptyStateSection() },
    CatalogSection(R.string.cat_loading) { LoadingSection() },
    CatalogSection(R.string.cat_refresh) { RefreshSection() },
    CatalogSection(R.string.cat_dialogs) { DialogsSection() },
    CatalogSection(R.string.cat_snackbar) { SnackbarSection() },
    CatalogSection(R.string.cat_pickers) { PickersSection() },
    CatalogSection(R.string.cat_menus) { MenusSection() },
    CatalogSection(R.string.cat_navigation) { NavigationSection() },
    CatalogSection(R.string.cat_fabs) { FabsSection() },
    CatalogSection(R.string.cat_overlay) { OverlaySection() },
    CatalogSection(R.string.cat_screens) { onOpenScreen -> ScreensSection(onOpenScreen) }
)

/** Number of lazy-list items of the catalog: a header and a content item per section, plus two spacers. */
internal val CatalogItemCount: Int get() = CatalogSections.size * 2 + 2

@Composable
private fun CatalogList(onOpenScreen: (DemoScreen) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = FormaSpacing.horizontalPadding()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }
        CatalogSections.forEach { section ->
            item { FormaSectionHeader(title = stringResource(section.title)) }
            item { section.content(onOpenScreen) }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}
