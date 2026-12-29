/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.provider.FormaThemeClient

/**
 * Holds the shared theme config of the Forma Settings app.
 *
 * Loads the stored config from the provider once, applies [ThemeEvent]s through [reduceThemeEvent]
 * and writes every change back to the provider, in order.
 */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val mutableConfig = MutableStateFlow<FormaConfigSnapshot>(FormaPresets.Playful)

    /** Current config; starts with the Playful preset until the stored one is loaded. */
    val config: StateFlow<FormaConfigSnapshot> = mutableConfig.asStateFlow()

    /** Set on the first user edit so a late initial load cannot overwrite it. */
    private var hasLocalEdit = false

    /** Conflated and consumed sequentially: writes reach the provider in order, last one wins. */
    private val pendingWrites = Channel<FormaConfigSnapshot>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                FormaThemeClient.queryConfig(getApplication(), FormaPresets.Playful)
            }
            if (!hasLocalEdit) mutableConfig.value = loaded
        }
        viewModelScope.launch(Dispatchers.IO) {
            for (pending in pendingWrites) {
                FormaThemeClient.updateConfig(getApplication(), pending)
            }
        }
    }

    /**
     * Applies [event] to the config and persists the result.
     *
     * @throws IllegalArgumentException if the event carries invalid data (e.g. malformed import JSON);
     *   the config stays unchanged in that case.
     */
    fun onEvent(event: ThemeEvent) {
        val newConfig = reduceThemeEvent(mutableConfig.value, event)
        hasLocalEdit = true
        mutableConfig.value = newConfig
        pendingWrites.trySend(newConfig)
    }
}
