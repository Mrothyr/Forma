/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollToIndex
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Composes every tab of the sample app, so a crash in any catalog section fails the build. */
@RunWith(RobolectricTestRunner::class)
class SmokeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun catalogComposesEverySection() {
        // The catalog contains endless animations (loading indicators, wavy slider): drive the clock by hand.
        rule.mainClock.autoAdvance = false
        rule.setContent { FormaTheme(config = FormaPresets.Playful) { CatalogTab() } }
        for (index in 0 until CatalogItemCount) {
            rule.onAllNodes(hasScrollAction()).onFirst().performScrollToIndex(index)
            rule.mainClock.advanceTimeBy(FrameStepMillis)
        }
    }

    @Test
    fun themeTabComposesEverySection() {
        rule.setContent {
            FormaTheme(config = FormaPresets.Corporate) {
                ThemeTab(state = FormaPresets.Corporate, onEvent = {})
            }
        }
        for (index in 0 until ThemeItemCount) {
            rule.onAllNodes(hasScrollAction()).onFirst().performScrollToIndex(index)
            rule.waitForIdle()
        }
    }

    @Test
    fun everyDemoScreenComposes() {
        rule.mainClock.autoAdvance = false
        var screen by mutableStateOf(DemoScreen.entries.first())
        rule.setContent { FormaTheme(config = FormaPresets.Playful) { DemoScreenHost(screen = screen, onClose = {}) } }
        for (entry in DemoScreen.entries) {
            screen = entry
            rule.mainClock.advanceTimeBy(FrameStepMillis)
        }
    }

    @Test
    fun appWithTabsRenders() {
        rule.setContent {
            FormaTheme(config = FormaPresets.Minimal) {
                SampleApp(state = FormaPresets.Minimal, onEvent = {})
            }
        }
        rule.waitForIdle()
    }

    private companion object {
        /** Number of items in the theme list. */
        const val ThemeItemCount = 13

        const val FrameStepMillis = 200L
    }
}
