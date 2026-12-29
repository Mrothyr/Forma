/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.meekorah.forma.LocalCallColors
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of components that had none: call colors, wavy slider and preview tiles. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaMiscScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    @Test
    fun formaCallColors() {
        val name = "FormaCallColors_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            val calls = LocalCallColors.current
            val swatches = listOf(
                "A" to (calls.answer to calls.onAnswer),
                "a" to (calls.answerContainer to calls.onAnswerContainer),
                "D" to (calls.decline to calls.onDecline),
                "d" to (calls.declineContainer to calls.onDeclineContainer),
                "H" to (calls.hold to calls.onHold),
                "h" to (calls.holdContainer to calls.onHoldContainer)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                swatches.forEach { (label, colors) -> Swatch(label, colors.first, colors.second) }
            }
        }
    }

    @Test
    fun formaWavySlider() {
        val name = "FormaWavySlider_${colorModeName(colorMode)}"
        // At rest (isPlaying = false) the wave is a straight line, which is deterministic.
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            Column(modifier = Modifier.width(240.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormaWavySlider(value = 0.0f, onValueChange = {})
                FormaWavySlider(value = 0.4f, onValueChange = {})
                FormaWavySlider(value = 1.0f, onValueChange = {})
            }
        }
    }

    @Test
    fun formaPreviewTile() {
        val name = "FormaPreviewTile_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormaPreviewTile(label = "Selected", selected = true, onClick = {}, showCheckmark = true) {
                    FormaText(text = "Aa")
                }
                FormaPreviewTile(label = "Other", selected = false, onClick = {}, supporting = "Supporting") {
                    FormaText(text = "Aa")
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun Swatch(label: String, container: Color, content: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(container, RoundedCornerShape(8.dp))
            .padding(4.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        FormaText(text = label, color = content)
    }
}
