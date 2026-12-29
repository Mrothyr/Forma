/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/**
 * Screenshots of the overlay components that open their own window: pickers, bottom sheet and
 * dropdown menu. The window node (dialog or popup) is captured, not the test root.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaPickerScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    private fun captureWindow(base: String, matcher: SemanticsMatcher, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            FormaTheme(config = testConfig(colorMode = colorMode)) {
                Box(modifier = Modifier.fillMaxSize().padding(8.dp)) { content() }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(matcher).captureRoboImage(filePath = "src/test/screenshots/${base}_${colorModeName(colorMode)}.png")
    }

    @Test
    fun formaNumberPickerDialog() = captureWindow("FormaNumberPickerDialog", isDialog()) {
        FormaNumberPickerDialog(
            numbers = listOf("+49 170 1234567", "+49 30 7654321", "+1 555 0100"),
            onDismissRequest = {},
            onNumberSelected = {},
            numberSupporting = { if (it.startsWith("+49 170")) "Mobile" else "Home" },
            isSelected = { it == "+49 30 7654321" }
        )
    }

    @Test
    fun formaTimePickerDialog() = captureWindow("FormaTimePickerDialog", isDialog()) {
        FormaTimePickerDialog(
            visible = true,
            onDismiss = {},
            onTimeSelected = {},
            initialTime = "09:30",
            is24Hour = true,
            confirmText = "OK",
            dismissText = "Cancel"
        )
    }

    @Test
    fun formaDatePickerDialog() = captureWindow("FormaDatePickerDialog", isDialog()) {
        FormaDatePickerDialog(
            visible = true,
            onDismiss = {},
            onDateSelected = {},
            initialDate = "2025-01-15",
            confirmText = "OK",
            dismissText = "Cancel"
        )
    }

    @Test
    fun formaBottomSheet() = captureWindow("FormaBottomSheet", isDialog()) {
        FormaBottomSheet(
            onDismissRequest = {},
            title = "Sort by",
            supportingText = "Choose how entries are ordered",
            confirmAction = FormaDialogAction(label = "Apply", onClick = {}),
            dismissAction = FormaDialogAction(label = "Cancel", onClick = {})
        ) {
            FormaText(text = "Name", modifier = Modifier.padding(16.dp))
            FormaText(text = "Date added", color = FormaDesign.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
        }
    }

    /**
     * The popup window of a dropdown menu cannot be captured, so the items are rendered inline on the menu's
     * surface; opening and clicking is covered by [FormaDialogBehaviorTest].
     */
    @Test
    fun formaDropdownMenuItems() {
        captureFormaScreenshot("FormaDropdownMenuItems_${colorModeName(colorMode)}", testConfig(colorMode = colorMode)) {
            androidx.compose.material3.Surface(
                shape = FormaDesign.shapes.large,
                color = FormaDesign.colorScheme.surfaceContainer,
                shadowElevation = 3.dp
            ) {
                androidx.compose.foundation.layout.Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    FormaDropdownMenuItem(
                        text = { FormaText(text = "Edit") },
                        onClick = {},
                        leadingIcon = { FormaIcon(imageVector = Icons.Default.Edit, contentDescription = null) }
                    )
                    FormaDropdownMenuItem(text = { FormaText(text = "Disabled") }, onClick = {}, enabled = false)
                    FormaDropdownMenuItem(
                        text = { FormaText(text = "Delete") },
                        onClick = {},
                        leadingIcon = { FormaIcon(imageVector = Icons.Default.Delete, contentDescription = null) },
                        destructive = true
                    )
                }
            }
        }
    }
}
