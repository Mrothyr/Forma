/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaVersion
import net.meekorah.forma.fromJson
import net.meekorah.forma.toJson

/**
 * ContentProvider that serves the shared Forma theme configuration.
 *
 * Register in the host app's manifest:
 * ```xml
 * <provider android:name="net.meekorah.forma.provider.FormaThemeProvider"
 *     android:authorities="net.meekorah.forma.theme"
 *     android:exported="true"
 *     android:readPermission="net.meekorah.forma.permission.THEME"
 *     android:writePermission="net.meekorah.forma.permission.THEME" />
 * ```
 */
class FormaThemeProvider : ContentProvider() {

    private companion object {
        const val CODE_CONFIG = 1
        const val CODE_VERSION = 2

        const val PREFS_NAME = "forma_theme_provider"
        const val KEY_CONFIG_JSON = "config_json"
        const val KEY_CONFIG_VERSION = "config_version"

        val CARD_ROUNDNESS_RANGE = 5..32
        val FONT_SCALE_RANGE = 0.5f..2.0f

        val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(FormaThemeContract.AUTHORITY, "config", CODE_CONFIG)
            addURI(FormaThemeContract.AUTHORITY, "version", CODE_VERSION)
        }
    }

    @Volatile
    private var configVersion: Long = 0

    private fun prefs(context: Context) =
        context.createDeviceProtectedStorageContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        configVersion = prefs(ctx).getLong(KEY_CONFIG_VERSION, 0)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: return null
        return when (uriMatcher.match(uri)) {
            CODE_CONFIG -> queryConfig(ctx)
            CODE_VERSION -> queryVersion()
            else -> null
        }
    }

    private fun queryConfig(ctx: Context): Cursor {
        val json = prefs(ctx).getString(KEY_CONFIG_JSON, null)
            ?: FormaPresets.Playful.toJson()
        val cursor = MatrixCursor(
            arrayOf(
                FormaThemeContract.COLUMN_CONFIG_JSON,
                FormaThemeContract.COLUMN_CONFIG_VERSION
            )
        )
        cursor.addRow(arrayOf(json, configVersion))
        return cursor
    }

    private fun queryVersion(): Cursor {
        val cursor = MatrixCursor(
            arrayOf(
                FormaThemeContract.COLUMN_PROVIDER_VERSION,
                FormaThemeContract.COLUMN_FORMA_VERSION,
                FormaThemeContract.COLUMN_CONFIG_VERSION
            )
        )
        cursor.addRow(
            arrayOf(
                FormaThemeContract.PROVIDER_VERSION,
                FormaVersion.NAME,
                configVersion
            )
        )
        return cursor
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        if (uriMatcher.match(uri) != CODE_CONFIG) return 0
        val ctx = context ?: return 0
        val json = values?.getAsString(FormaThemeContract.COLUMN_CONFIG_JSON) ?: return 0

        val snapshot = try {
            FormaConfigSnapshot.fromJson(json)
        } catch (_: IllegalArgumentException) {
            // SerializationException is an IllegalArgumentException: malformed or invalid JSON.
            return 0
        }
        if (!hasValidRanges(snapshot)) return 0

        synchronized(this) {
            configVersion++
            prefs(ctx).edit()
                .putString(KEY_CONFIG_JSON, json)
                .putLong(KEY_CONFIG_VERSION, configVersion)
                .apply()
        }

        ctx.contentResolver.notifyChange(FormaThemeContract.CONFIG_URI, null)
        return 1
    }

    /** Rejects values from other apps that would break layout or typography (e.g. `fontScale = 0`). */
    private fun hasValidRanges(config: FormaConfigSnapshot): Boolean =
        config.cardRoundness in CARD_ROUNDNESS_RANGE &&
            config.fontScale.isFinite() &&
            config.fontScale in FONT_SCALE_RANGE

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun getType(uri: Uri): String? = null
}
