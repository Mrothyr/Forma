/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable

/** Text input field visual style. */
@Serializable
enum class FormaInputStyle {
    /** Filled background with bottom indicator. */
    Filled,
    /** Border outline, transparent fill. */
    Outlined
}
