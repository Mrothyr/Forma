/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.shape.FORMA_AVATAR_SHAPE_CIRCLE
import net.meekorah.forma.shape.FORMA_AVATAR_SHAPE_COOKIE_9
import net.meekorah.forma.shape.FORMA_AVATAR_SHAPE_SQUIRCLE
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of the settings widgets: selector rows, roundness slider, slider item and swatch row. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaSettingsWidgetsScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    @Test
    fun formaAvatarShapeSelectorRow() {
        val name = "FormaAvatarShapeSelectorRow_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            FormaAvatarShapeSelectorRow(
                headline = "Avatar shape",
                supporting = "Shape of contact avatars",
                options = listOf(
                    "Squircle" to FORMA_AVATAR_SHAPE_SQUIRCLE,
                    "Circle" to FORMA_AVATAR_SHAPE_CIRCLE,
                    "Cookie" to FORMA_AVATAR_SHAPE_COOKIE_9
                ),
                selectedValue = FORMA_AVATAR_SHAPE_CIRCLE,
                onValueChange = {},
                modifier = Modifier.width(360.dp)
            )
        }
    }

    @Test
    fun formaVisualOptionSelectorRow() {
        val name = "FormaVisualOptionSelectorRow_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            FormaVisualOptionSelectorRow(
                headline = "Density",
                supporting = "Spacing of lists",
                leadingIcon = Icons.Outlined.Tune,
                options = listOf("Compact" to 0, "Standard" to 1, "Comfortable" to 2),
                selectedValue = 1,
                onValueChange = {},
                modifier = Modifier.width(360.dp)
            ) { value, _ ->
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = (12 + value * 6).dp)
                        .background(
                            net.meekorah.forma.FormaDesign.colorScheme.primary,
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }

    @Test
    fun formaInteractiveRoundnessSlider() {
        val name = "FormaInteractiveRoundnessSlider_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            FormaInteractiveRoundnessSlider(
                headline = "Corner roundness",
                supporting = "Applies to all cards",
                value = 20f,
                valueRange = 5f..32f,
                steps = 0,
                onValueChange = {},
                onValueChangeFinished = {},
                modifier = Modifier.width(360.dp)
            )
        }
    }

    @Test
    fun formaSliderListItem() {
        val name = "FormaSliderListItem_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            Column(modifier = Modifier.width(360.dp)) {
                FormaSliderListItem(
                    headline = "Font scale",
                    supporting = "Relative text size",
                    leadingIcon = Icons.Outlined.Tune,
                    value = 0.5f,
                    onValueChange = {}
                )
                FormaSliderListItem(
                    headline = "Volume",
                    value = 40f,
                    valueRange = 0f..100f,
                    onValueChange = {},
                    enabled = false
                )
            }
        }
    }

    @Test
    fun formaColorSwatchRow() {
        val name = "FormaColorSwatchRow_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, testConfig(colorMode = colorMode)) {
            val colors = formaSwatchPalette(count = 6)
            Box(modifier = Modifier.width(360.dp), contentAlignment = Alignment.CenterStart) {
                FormaColorSwatchRow(
                    colors = colors,
                    selectedColor = colors[2],
                    onColorSelected = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
