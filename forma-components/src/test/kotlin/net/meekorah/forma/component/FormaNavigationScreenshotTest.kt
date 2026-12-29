/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of navigation components: navigation bar, rail and tabs. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaNavigationScreenshotTest(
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
    fun formaNavigationBar() = shot("FormaNavigationBar") {
        FormaNavigationBar(modifier = Modifier.width(360.dp)) {
            listOf(Icons.Default.Home to "Home", Icons.Default.Favorite to "Favorites", Icons.Default.Settings to "Settings")
                .forEachIndexed { index, (icon, label) ->
                    FormaNavigationBarItem(
                        selected = index == 1,
                        onClick = {},
                        icon = { FormaIcon(imageVector = icon, contentDescription = null) },
                        label = { FormaText(text = label) }
                    )
                }
        }
    }

    @Test
    fun formaNavigationRail() = shot("FormaNavigationRail") {
        FormaNavigationRail(modifier = Modifier.height(320.dp)) {
            listOf(Icons.Default.Home to "Home", Icons.Default.Favorite to "Favorites", Icons.Default.Settings to "Settings")
                .forEachIndexed { index, (icon, label) ->
                    FormaNavigationRailItem(
                        selected = index == 0,
                        onClick = {},
                        icon = { FormaIcon(imageVector = icon, contentDescription = null) },
                        label = { FormaText(text = label) }
                    )
                }
        }
    }

    @Test
    fun formaTabRow() = shot("FormaTabRow") {
        Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FormaTabRow(selectedTabIndex = 1) {
                listOf("Theme", "Catalog", "About").forEachIndexed { index, title ->
                    FormaTab(selected = index == 1, onClick = {}, text = { FormaText(text = title) })
                }
            }
            FormaTabRow(selectedTabIndex = 0) {
                FormaTab(selected = true, onClick = {}, icon = { FormaIcon(imageVector = Icons.Default.Home, contentDescription = "Home") })
                FormaTab(selected = false, onClick = {}, icon = { FormaIcon(imageVector = Icons.Default.Settings, contentDescription = "Settings") })
            }
        }
    }
}
