/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.provider

import android.net.Uri

/**
 * Contract constants shared between [FormaThemeProvider] (server) and
 * [FormaThemeClient] (consumer).
 */
object FormaThemeContract {

    const val AUTHORITY = "net.meekorah.forma.theme"

    const val PERMISSION = "net.meekorah.forma.permission.THEME"

    /** Full config snapshot as JSON. */
    val CONFIG_URI: Uri = Uri.parse("content://$AUTHORITY/config")

    /** Provider metadata (versions). */
    val VERSION_URI: Uri = Uri.parse("content://$AUTHORITY/version")

    // Column names for CONFIG_URI query
    const val COLUMN_CONFIG_JSON = "config_json"
    const val COLUMN_CONFIG_VERSION = "config_version"

    // Column names for VERSION_URI query
    const val COLUMN_PROVIDER_VERSION = "provider_version"
    const val COLUMN_FORMA_VERSION = "forma_version"

    /** Current provider protocol version. */
    const val PROVIDER_VERSION = 1
}
