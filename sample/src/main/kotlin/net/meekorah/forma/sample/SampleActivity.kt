/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import net.meekorah.forma.FormaTheme

class SampleActivity : ComponentActivity() {

    private val viewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Benchmarks start a single screen directly, see :macrobenchmark.
        val benchmarkTarget = intent.getStringExtra(ExtraBenchmarkTarget)

        setContent {
            val config by viewModel.config.collectAsState()
            FormaTheme(config = config) {
                when (benchmarkTarget) {
                    BenchmarkContacts -> DemoScreenHost(screen = DemoScreen.Contacts, onClose = ::finish)
                    BenchmarkCatalog -> CatalogTab()
                    else -> SampleApp(
                        state = config,
                        onEvent = viewModel::onEvent
                    )
                }
            }
        }
    }

    internal companion object {
        /** Intent extra that selects a screen for benchmarks instead of the app. */
        const val ExtraBenchmarkTarget = "forma.benchmark.target"

        /** Value of [ExtraBenchmarkTarget]: the long contact list. */
        const val BenchmarkContacts = "contacts"

        /** Value of [ExtraBenchmarkTarget]: the component catalog. */
        const val BenchmarkCatalog = "catalog"
    }
}
