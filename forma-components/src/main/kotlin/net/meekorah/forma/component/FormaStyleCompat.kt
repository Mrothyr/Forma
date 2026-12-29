@file:Suppress("DEPRECATION")
/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */

/**
 * Backward-compatibility typealiases for style classes that moved to `net.meekorah.forma`
 * during the Phase 2 module split. New code should import from the canonical locations.
 */
package net.meekorah.forma.component

/** Deprecated alias of [net.meekorah.forma.FormaSurfaceStyle]. */
@Deprecated(
    "Moved to net.meekorah.forma.FormaSurfaceStyle",
    replaceWith = ReplaceWith("net.meekorah.forma.FormaSurfaceStyle")
)
typealias FormaSurfaceStyle = net.meekorah.forma.FormaSurfaceStyle

/** Deprecated alias of [net.meekorah.forma.FormaAvatarStyle]. */
@Deprecated(
    "Moved to net.meekorah.forma.FormaAvatarStyle",
    replaceWith = ReplaceWith("net.meekorah.forma.FormaAvatarStyle")
)
typealias FormaAvatarStyle = net.meekorah.forma.FormaAvatarStyle
