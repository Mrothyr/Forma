/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.provider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import net.meekorah.forma.FormaConfig
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDefaults
import net.meekorah.forma.toSnapshot

/**
 * Compose integration that observes the shared [FormaThemeProvider] and
 * returns the current [FormaConfigSnapshot].
 *
 * All ContentResolver operations run on [Dispatchers.IO].
 *
 * Falls back to [fallback] while the initial query is in flight and when
 * the provider is unavailable (e.g. not installed).
 */
@Composable
fun rememberSharedFormaConfig(
    fallback: FormaConfig = FormaDefaults
): FormaConfigSnapshot {
    val context = LocalContext.current.applicationContext
    val fallbackSnapshot = remember(fallback) { fallback.toSnapshot() }
    var config by remember { mutableStateOf(fallbackSnapshot) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Conflated trigger: queries run strictly one after another, so a slow
    // older query can never overwrite the result of a newer one.
    val refreshRequests = remember { Channel<Unit>(Channel.CONFLATED) }
    fun requery() {
        refreshRequests.trySend(Unit)
    }

    LaunchedEffect(context, fallbackSnapshot) {
        requery() // initial query
        for (request in refreshRequests) {
            config = withContext(Dispatchers.IO) {
                FormaThemeClient.queryConfig(context, fallbackSnapshot)
            }
        }
    }

    // ContentObserver — re-queries when provider notifies a change
    DisposableEffect(context) {
        val observer = FormaThemeClient.registerObserver(context) {
            requery()
        }
        onDispose {
            FormaThemeClient.unregisterObserver(context, observer)
        }
    }

    // ON_RESUME re-query — catches missed observer notifications
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                requery()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return config
}
