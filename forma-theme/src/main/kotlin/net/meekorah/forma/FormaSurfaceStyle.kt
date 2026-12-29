/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import androidx.compose.runtime.Immutable

/**
 * Legacy surface style controlling card and divider visibility.
 *
 * @deprecated Replaced by [FormaFrameStyle] in Phase 2. Kept for backward
 * compatibility — new code should read [LocalFormaFrameStyle] instead.
 */
@Immutable
data class FormaSurfaceStyle(
    /** Whether grouped items are drawn as cards. */
    val showCards: Boolean,
    /** Whether grouped items are separated by dividers. */
    val showDividers: Boolean
)
