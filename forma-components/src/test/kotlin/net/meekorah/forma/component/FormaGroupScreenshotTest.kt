/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaFrameStyle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaGroupScreenshotTest(
    private val frameStyle: FormaFrameStyle,
    private val density: FormaDensity,
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_{1}_{2}")
        fun params(): List<Array<Any>> = FormaFrameStyle.entries.flatMap { frame ->
            FormaDensity.entries.flatMap { density ->
                TestColorMode.entries.map { color ->
                    arrayOf(frame, density, color)
                }
            }
        }
    }

    @Test
    fun formaExpressiveGroup() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaExpressiveGroup_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            FormaExpressiveGroup(title = "Settings", icon = Icons.Default.Settings) {
                item { FormaListItem(headline = "General") }
                item { FormaListItem(headline = "Display") }
                item { FormaListItem(headline = "Sound") }
            }
        }
    }

    @Test
    fun formaExpressiveCard() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaExpressiveCard_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Column {
                FormaExpressiveCard {
                    FormaListItem(headline = "Card content")
                }
            }
        }
    }
}
