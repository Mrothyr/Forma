/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable

/** Shadow/elevation strategy for card surfaces. */
@Serializable
enum class FormaElevationStyle {
    /** No shadows — surfaces distinguished by color only. */
    Flat,
    /** Subtle shadow on grouped containers. */
    Subtle,
    /** Prominent shadows — raised card appearance. */
    Raised
}
