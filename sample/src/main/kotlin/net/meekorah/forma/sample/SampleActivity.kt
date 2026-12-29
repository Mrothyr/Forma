/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaTheme
import net.meekorah.forma.provider.FormaThemeClient

class SampleActivity : ComponentActivity() {

    private var config by mutableStateOf<FormaConfigSnapshot>(FormaPresets.Playful)

    /** Set on the first user edit so a late initial load cannot overwrite it. */
    private var hasLocalEdit = false

    /** Conflated and consumed sequentially: writes reach the provider in order, last one wins. */
    private val pendingWrites = Channel<FormaConfigSnapshot>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load existing config from provider; falls back to the Playful preset
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                FormaThemeClient.queryConfig(this@SampleActivity, FormaPresets.Playful)
            }
            if (!hasLocalEdit) config = loaded
        }
        lifecycleScope.launch(Dispatchers.IO) {
            for (pending in pendingWrites) {
                FormaThemeClient.updateConfig(this@SampleActivity, pending)
            }
        }

        setContent {
            FormaTheme(config = config) {
                SampleApp(
                    state = config,
                    onEvent = ::handleThemeEvent
                )
            }
        }
    }

    private fun handleThemeEvent(event: ThemeEvent) {
        val newConfig = reduceThemeEvent(config, event)
        hasLocalEdit = true
        config = newConfig
        pendingWrites.trySend(newConfig)
    }
}
