/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable

/** Global spacing density — controls padding, gaps, min heights. */
@Serializable
enum class FormaDensity {
    /** Tight spacing: smaller padding, reduced gaps. Info-dense. */
    Compact,
    /** Current Kallisto defaults. */
    Standard,
    /** Extra breathing room: larger padding, wider gaps. */
    Comfortable
}
