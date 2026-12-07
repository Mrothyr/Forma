/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable

/** How grouped item containers are rendered — MUI Frame equivalent. */
@Serializable
enum class FormaFrameStyle {
    /** Surface cards with background fill and shaped corners. */
    Card,
    /** Surface with border stroke, no fill — lighter visual weight. */
    Outlined,
    /** Flat layout with thin dividers between items. */
    Divider,
    /** No visual container — items float directly on background. */
    None
}
