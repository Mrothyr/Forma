/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of the top app bars. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaTopBarScreenshotTest(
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
    fun formaTopAppBar() = shot("FormaTopAppBar") {
        Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormaTopAppBar(titleContent = { FormaText(text = "Title") })
            FormaTopAppBar(
                titleContent = { FormaText(text = "With back") },
                onBack = {},
                actions = {
                    FormaTopBarIconButton(onClick = {}, icon = Icons.Default.Search, contentDescription = "Search")
                }
            )
        }
    }

    @Test
    fun formaMenuTopAppBar() = shot("FormaMenuTopAppBar") {
        FormaMenuTopAppBar(text = "Menu title", onBackClick = {}, modifier = Modifier.width(360.dp))
    }
}
