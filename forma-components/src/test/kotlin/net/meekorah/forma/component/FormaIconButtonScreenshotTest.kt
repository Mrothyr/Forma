/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of icon buttons and the floating action button. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaIconButtonScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    private fun shot(base: String, content: @androidx.compose.runtime.Composable () -> Unit) =
        captureFormaScreenshot("${base}_${colorModeName(colorMode)}", testConfig(colorMode = colorMode), content)

    @Test
    fun formaIconButtons() = shot("FormaIconButtons") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormaIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite")
            FormaIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite", enabled = false)
            FormaTonalIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite")
            FormaTonalIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite", enabled = false)
            FormaTopBarIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite")
        }
    }

    @Test
    fun formaFloatingActionButton() = shot("FormaFloatingActionButton") {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FormaFloatingActionButton(onClick = {}) { FormaIcon(imageVector = Icons.Default.Add, contentDescription = "Add") }
        }
    }
}
