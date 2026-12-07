/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable

/** Tri-state color mode governing light/dark theme selection. */
@Serializable
enum class FormaColorMode {
    /** Follow the system-wide dark-mode setting. */
    SYSTEM,
    /** Force light theme regardless of system setting. */
    LIGHT,
    /** Force dark theme regardless of system setting. */
    DARK
}
