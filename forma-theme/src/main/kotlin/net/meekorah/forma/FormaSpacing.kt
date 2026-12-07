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

    /** Standard list content padding. */
    @Composable
    fun listContentPadding(): PaddingValues = PaddingValues(
        start = horizontalPadding(),
        end = horizontalPadding(),
        top = 8.dp,
        bottom = sectionGap()
    )
}
