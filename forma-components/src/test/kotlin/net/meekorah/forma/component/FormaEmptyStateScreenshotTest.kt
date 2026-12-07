/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaEmptyStateScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    @Test
    fun formaEmptyState() {
        val config = testConfig(colorMode = colorMode)
        val name = "FormaEmptyState_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, config) {
            FormaEmptyState(
                icon = Icons.Outlined.SearchOff,
                title = "No results",
                message = "Try a different search term."
            )
        }
    }
}
