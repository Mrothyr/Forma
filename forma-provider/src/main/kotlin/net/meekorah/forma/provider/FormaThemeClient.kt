/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.provider

import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.fromJson
import net.meekorah.forma.toJson

/**
 * Client-side helpers for querying and updating the shared Forma theme
 * via [FormaThemeProvider].
 *
 * Every method degrades gracefully — no crashes if the provider is
 * missing, uninstalled, or the caller lacks the signature permission.
 */
object FormaThemeClient {

    /**
     * Query the current config from the provider.
     * Returns [fallback] if the provider is unreachable or returns invalid data.
     *
     * **Must be called on a background thread** (performs IPC + disk I/O).
     */
    fun queryConfig(
        context: Context,
        fallback: FormaConfigSnapshot
    ): FormaConfigSnapshot {
        return try {
            val resolver = context.applicationContext.contentResolver
            resolver.query(
                FormaThemeContract.CONFIG_URI,
                arrayOf(FormaThemeContract.COLUMN_CONFIG_JSON),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val json = cursor.getString(
                        cursor.getColumnIndexOrThrow(FormaThemeContract.COLUMN_CONFIG_JSON)
                    )
                    FormaConfigSnapshot.fromJson(json)
                } else null
            } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    /**
     * Push a new config to the provider.
     * Returns `true` on success.
     *
     * **Must be called on a background thread.**
     */
    fun updateConfig(context: Context, config: FormaConfigSnapshot): Boolean {
        return try {
            val values = ContentValues().apply {
                put(FormaThemeContract.COLUMN_CONFIG_JSON, config.toJson())
            }
            val rows = context.applicationContext.contentResolver
                .update(FormaThemeContract.CONFIG_URI, values, null, null)
            rows > 0
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Quick check whether the provider is reachable.
     */
    fun isProviderAvailable(context: Context): Boolean {
        return try {
            val resolver = context.applicationContext.contentResolver
            resolver.query(
                FormaThemeContract.VERSION_URI,
                null, null, null, null
            )?.use { it.moveToFirst() } ?: false
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Register a [ContentObserver] that fires [onChange] whenever the
     * shared config is updated. Returns the observer so the caller can
     * [unregisterObserver] later.
     *
     * The callback is dispatched on the **main thread**.
     */
    fun registerObserver(
        context: Context,
        onChange: () -> Unit
    ): ContentObserver? {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                onChange()
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
                onChange()
            }
        }
        return try {
            context.applicationContext.contentResolver.registerContentObserver(
                FormaThemeContract.CONFIG_URI, false, observer
            )
            observer
        } catch (_: Exception) {
            // Provider not installed — Android 17+ throws SecurityException
            null
        }
    }

    /**
     * Unregister a previously registered observer.
     */
    fun unregisterObserver(context: Context, observer: ContentObserver?) {
        if (observer == null) return
        try {
            context.applicationContext.contentResolver.unregisterContentObserver(observer)
        } catch (_: Exception) {
            // Ignore — observer may already be unregistered
        }
    }
}
