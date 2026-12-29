/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaFrameStyle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaButtonScreenshotTest(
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
    fun formaExpressiveButton() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaExpressiveButton_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Column {
                FormaExpressiveButton(
                    label = "Primary",
                    onClick = {},
                    icon = Icons.Default.Add
                )
                Spacer(modifier = Modifier.height(8.dp))
                FormaExpressiveButton(
                    label = "Tonal",
                    onClick = {}
                )
            }
        }
    }

    @Test
    fun formaFilterChip() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaFilterChip_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Row {
                FormaFilterChip(
                    label = "Active",
                    selected = true,
                    onClick = { _ -> }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FormaFilterChip(
                    label = "Inactive",
                    selected = false,
                    onClick = { _ -> }
                )
            }
        }
    }

    @Test
    fun formaToggleButton() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaToggleButton_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Row {
                FormaToggleButton(
                    label = "On",
                    checked = true,
                    onCheckedChange = {}
                )
                Spacer(modifier = Modifier.width(8.dp))
                FormaToggleButton(
                    label = "Off",
                    checked = false,
                    onCheckedChange = {}
                )
            }
        }
    }

    @Test
    fun formaActionButton() {
        val config = testConfig(frameStyle, density, colorMode)
        val name = "FormaActionButton_${permutationName(frameStyle, density, colorMode)}"
        captureFormaScreenshot(name, config) {
            Column {
                FormaActionButton(onClick = {}, text = "Filled", icon = Icons.Default.Add)
                Spacer(modifier = Modifier.height(8.dp))
                FormaActionButton(onClick = {}, text = "Tonal", style = FormaActionButtonStyle.Tonal)
                Spacer(modifier = Modifier.height(8.dp))
                FormaActionButton(onClick = {}, text = "Outlined", style = FormaActionButtonStyle.Outlined)
            }
        }
    }
}
