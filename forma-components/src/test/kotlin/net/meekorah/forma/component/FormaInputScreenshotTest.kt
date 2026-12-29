/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of input components: text fields, checkbox, switch. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaInputScreenshotTest(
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
    fun formaTextField() = shot("FormaTextField") {
        Column(modifier = Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FormaTextField(value = "", onValueChange = {}, label = "Name", placeholder = "Placeholder", singleLine = true)
            FormaTextField(
                value = "Rene", onValueChange = {}, label = "Name", supportingText = "Shown to others",
                leadingIcon = Icons.Default.Search, singleLine = true
            )
            FormaTextField(
                value = "Invalid", onValueChange = {}, label = "Name", supportingText = "Error text",
                isError = true, singleLine = true
            )
            FormaTextField(value = "Disabled", onValueChange = {}, label = "Name", enabled = false, singleLine = true)
        }
    }

    @Test
    fun formaTextFieldListItem() = shot("FormaTextFieldListItem") {
        Column(modifier = Modifier.width(360.dp)) {
            FormaTextFieldListItem(
                headline = "Display name", supporting = "Visible to others", leadingIcon = Icons.Default.Search,
                value = "Rene", onValueChange = {}
            )
            FormaTextFieldListItem(headline = "Email", value = "invalid", onValueChange = {}, isError = true)
        }
    }

    @Test
    fun formaCheckboxAndSwitch() = shot("FormaCheckboxAndSwitch") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormaCheckbox(checked = true, onCheckedChange = {})
                FormaCheckbox(checked = false, onCheckedChange = {})
                FormaCheckbox(checked = true, onCheckedChange = {}, enabled = false)
                FormaCheckbox(checked = false, onCheckedChange = {}, enabled = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormaSwitch(checked = true, onCheckedChange = {})
                FormaSwitch(checked = false, onCheckedChange = {})
                FormaSwitch(checked = true, onCheckedChange = {}, enabled = false)
                FormaSwitch(checked = false, onCheckedChange = {}, enabled = false)
            }
        }
    }
}
