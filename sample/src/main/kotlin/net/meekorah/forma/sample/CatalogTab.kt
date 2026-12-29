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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.forma.component.FormaSectionHeader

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

@Composable
private fun CatalogList(onOpenScreen: (DemoScreen) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        // Input and buttons
        catalogSection(R.string.cat_buttons) { ButtonsSection() }
        catalogSection(R.string.cat_icon_buttons) { IconButtonsSection() }
        catalogSection(R.string.cat_chips) { ChipsSection() }
        catalogSection(R.string.cat_options) { OptionsSection() }
        catalogSection(R.string.cat_toggles) { TogglesSection() }
        catalogSection(R.string.cat_text_fields) { TextFieldsSection() }
        catalogSection(R.string.cat_sliders) { SlidersSection() }

        // Lists and content
        catalogSection(R.string.cat_list_items) { ListItemsSection() }
        catalogSection(R.string.cat_disabled_items) { DisabledItemsSection() }
        catalogSection(R.string.cat_avatars) { AvatarsSection() }
        catalogSection(R.string.cat_groups) { GroupsSection() }
        catalogSection(R.string.cat_cards) { CardsSection() }
        catalogSection(R.string.cat_swipe) { SwipeSection() }
        catalogSection(R.string.cat_reorder) { ReorderSection() }
        catalogSection(R.string.cat_alphabet) { AlphabetSection() }
        catalogSection(R.string.cat_empty_state) { EmptyStateSection() }
        catalogSection(R.string.cat_loading) { LoadingSection() }

        // Dialogs, navigation and screens
        catalogSection(R.string.cat_dialogs) { DialogsSection() }
        catalogSection(R.string.cat_pickers) { PickersSection() }
        catalogSection(R.string.cat_menus) { MenusSection() }
        catalogSection(R.string.cat_navigation) { NavigationSection() }
        catalogSection(R.string.cat_fabs) { FabsSection() }
        catalogSection(R.string.cat_overlay) { OverlaySection() }
        catalogSection(R.string.cat_screens) { ScreensSection(onOpenScreen) }

        item { Spacer(Modifier.height(32.dp)) }
    }
}

private fun LazyListScope.catalogSection(@StringRes title: Int, content: @Composable () -> Unit) {
    item { FormaSectionHeader(title = stringResource(title)) }
    item { content() }
}
