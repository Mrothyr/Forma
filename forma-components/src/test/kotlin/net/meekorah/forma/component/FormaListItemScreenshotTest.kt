/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Switch
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaFrameStyle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaListItemScreenshotTest(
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
    fun formaListItem() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaListItem_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Column {
                FormaListItem(
                    headline = "Alice Johnson",
                    supporting = "+1 555-0123",
                    leadingIcon = Icons.Default.Phone
                )
            }
        }
    }

    @Test
    fun formaSwitchListItem() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaSwitchListItem_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Column {
                FormaSwitchListItem(
                    headline = "Wi-Fi calling",
                    leadingIcon = Icons.Default.Phone,
                    checked = true,
                    onCheckedChange = {}
                )
            }
        }
    }
}
