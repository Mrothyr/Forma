/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized spacing values derived from [FormaDensity].
 *
 * Replaces all hardcoded dp values in components so that switching
 * [FormaDensity] tightens or loosens spacing globally.
 */
object FormaSpacing {

    /** Gap between items within a group. */
    @Composable
    fun groupItemGap(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 2.dp
        FormaDensity.Standard -> 3.dp
        FormaDensity.Comfortable -> 5.dp
    }

    /** Gap between sections/groups. */
    @Composable
    fun sectionGap(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 10.dp
        FormaDensity.Standard -> 16.dp
        FormaDensity.Comfortable -> 24.dp
    }

    /** Horizontal content padding for lists. */
    @Composable
    fun horizontalPadding(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 12.dp
        FormaDensity.Standard -> 16.dp
        FormaDensity.Comfortable -> 20.dp
    }

    /** Vertical padding inside list items. */
    @Composable
    fun itemVerticalPadding(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 8.dp
        FormaDensity.Standard -> 12.dp
        FormaDensity.Comfortable -> 16.dp
    }

    /** Gap between the leading element (avatar, icon) and the text of a list item. */
    @Composable
    fun itemSpacing(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 12.dp
        FormaDensity.Standard -> 16.dp
        FormaDensity.Comfortable -> 20.dp
    }

    /** Minimum height of a list item. */
    @Composable
    fun itemMinHeight(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 48.dp
        FormaDensity.Standard -> 56.dp
        FormaDensity.Comfortable -> 64.dp
    }

    /** Size of the leading avatar or selection tile of a list item. */
    @Composable
    fun itemAvatarSize(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 44.dp
        FormaDensity.Standard -> 48.dp
        FormaDensity.Comfortable -> 52.dp
    }

    /** Space above the title of a group or card. */
    @Composable
    fun groupHeaderTopPadding(): Dp = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> 8.dp
        FormaDensity.Standard -> 16.dp
        FormaDensity.Comfortable -> 24.dp
    }

    /** Padding around the content of an empty-state placeholder. */
    @Composable
    fun emptyStatePadding(): PaddingValues = when (LocalFormaDensity.current) {
        FormaDensity.Compact -> PaddingValues(horizontal = 24.dp, vertical = 32.dp)
        FormaDensity.Standard -> PaddingValues(horizontal = 32.dp, vertical = 48.dp)
        FormaDensity.Comfortable -> PaddingValues(horizontal = 40.dp, vertical = 64.dp)
    }

    /** Standard list content padding. */
    @Composable
    fun listContentPadding(): PaddingValues = PaddingValues(
        start = horizontalPadding(),
        end = horizontalPadding(),
        top = 8.dp,
        bottom = sectionGap()
    )
}
