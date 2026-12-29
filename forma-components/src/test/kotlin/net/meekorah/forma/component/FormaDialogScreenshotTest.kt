/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaTheme
import androidx.compose.ui.test.isDialog
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/**
 * Dialog screenshot test using inline content rendering.
 *
 * Compose dialogs open a separate window that Robolectric cannot capture via
 * `onRoot()`, so we render the dialog's visual content directly instead of
 * invoking [FormaConfirmationDialog].
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaDialogScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    @Test
    fun formaDialogContent() {
        val config = testConfig(colorMode = colorMode)
        val name = "FormaDialogContent_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, config) {
            FormaExpressiveCard {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Delete contact?",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This action cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    FormaExpressiveButton(
                        label = "Confirm",
                        onClick = {}
                    )
                }
            }
        }
    }

    @Test
    fun formaConfirmationDialogCompact() = captureConfirmationDialog(FormaDensity.Compact)

    @Test
    fun formaConfirmationDialogStandard() = captureConfirmationDialog(FormaDensity.Standard)

    @Test
    fun formaConfirmationDialogComfortable() = captureConfirmationDialog(FormaDensity.Comfortable)

    /** Captures the real dialog window (not the inline approximation above). */
    private fun captureConfirmationDialog(density: FormaDensity) {
        val name = "FormaConfirmationDialog_${density.name}_${colorModeName(colorMode)}"
        composeTestRule.setContent {
            FormaTheme(config = testConfig(density = density, colorMode = colorMode)) {
                FormaConfirmationDialog(
                    onDismissRequest = {},
                    onConfirm = {},
                    title = "Delete contact?",
                    message = "This action cannot be undone.",
                    icon = Icons.Default.Warning,
                    isDestructive = true
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isDialog(), useUnmergedTree = true).captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }
}
