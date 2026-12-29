/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape

/**
 * Immutable snapshot of avatar display preferences provided through [LocalFormaAvatarStyle].
 *
 * Controls whether contact photos, initials, colorful tinting, gradients,
 * and the geometric clip shape are applied when rendering a [FormaAvatar][net.meekorah.forma.component.FormaAvatar].
 */
@Immutable
data class FormaAvatarStyle(
    /** Show the contact photo when available. */
    val showPicture: Boolean,
    /** Show initials when no photo is shown. */
    val showFirstLetter: Boolean,
    /** Tint placeholder avatars per contact. */
    val colorful: Boolean,
    /** Draw a gradient behind placeholder avatars. */
    val gradient: Boolean,
    /** Clip shape of the avatar. */
    val shape: Shape
)
