/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import net.meekorah.forma.core.BuildConfig

/**
 * Semantic version of the Forma design system.
 * Independent of the host application version.
 *
 * Derived from `formaVersion` in `gradle.properties`, the single place where it is maintained.
 */
object FormaVersion {
    const val MAJOR = BuildConfig.VERSION_MAJOR
    const val MINOR = BuildConfig.VERSION_MINOR
    const val PATCH = BuildConfig.VERSION_PATCH
    const val NAME = "$MAJOR.$MINOR.$PATCH"
}
