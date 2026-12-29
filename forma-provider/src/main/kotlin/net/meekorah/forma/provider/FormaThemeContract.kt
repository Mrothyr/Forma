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

    /** Authority of the theme content provider. */
    const val AUTHORITY = "net.meekorah.forma.theme"

    /** Signature permission required to write the shared config. */
    const val PERMISSION = "net.meekorah.forma.permission.THEME"

    /** Full config snapshot as JSON. */
    val CONFIG_URI: Uri = Uri.parse("content://$AUTHORITY/config")

    /** Provider metadata (versions). */
    val VERSION_URI: Uri = Uri.parse("content://$AUTHORITY/version")

    // Column names for CONFIG_URI query
    /** Column holding the config as JSON. */
    const val COLUMN_CONFIG_JSON = "config_json"
    /** Column holding the config revision, incremented on every update. */
    const val COLUMN_CONFIG_VERSION = "config_version"

    // Column names for VERSION_URI query
    /** Column holding the provider protocol version. */
    const val COLUMN_PROVIDER_VERSION = "provider_version"
    /** Column holding the Forma library version of the provider. */
    const val COLUMN_FORMA_VERSION = "forma_version"

    /** Current provider protocol version. */
    const val PROVIDER_VERSION = 1
}
