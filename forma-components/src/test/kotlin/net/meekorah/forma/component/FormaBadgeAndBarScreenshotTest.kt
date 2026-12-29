/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of the circle badge and the floating-bar radius slider. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaBadgeAndBarScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    private val tabs = listOf(
        FormaFloatingBarTab("Home", Icons.Default.Home, Icons.Outlined.Home),
        FormaFloatingBarTab("Favorites", Icons.Default.Favorite, Icons.Outlined.FavoriteBorder),
        FormaFloatingBarTab("Settings", Icons.Default.Settings, Icons.Outlined.Settings)
    )

    private fun shot(base: String, content: @androidx.compose.runtime.Composable () -> Unit) =
        captureFormaScreenshot("${base}_${colorModeName(colorMode)}", testConfig(colorMode = colorMode), content)

    @Test
    fun formaCircleBadge() = shot("FormaCircleBadge") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormaCircleBadge { FormaText(text = "1") }
            FormaCircleBadge(size = 56.dp) { FormaIcon(imageVector = Icons.Default.Favorite, contentDescription = null) }
            FormaCircleBadge(
                size = 32.dp,
                color = FormaDesign.colorScheme.tertiaryContainer,
                contentColor = FormaDesign.colorScheme.onTertiaryContainer
            ) { FormaText(text = "A") }
        }
    }

    @Test
    fun formaFloatingBarSliderWithLabels() = shot("FormaFloatingBarSliderLabels") {
        FormaInteractiveFloatingBarSlider(
            headline = "Bar corner radius",
            supporting = "Shape of the floating bar",
            value = 28f,
            onValueChange = {},
            onValueChangeFinished = {},
            previewTabs = tabs,
            modifier = Modifier.width(360.dp)
        )
    }

    @Test
    fun formaFloatingBarSliderIconOnly() = shot("FormaFloatingBarSliderIconOnly") {
        FormaInteractiveFloatingBarSlider(
            headline = "Bar corner radius",
            supporting = null,
            value = 14f,
            iconOnly = true,
            onValueChange = {},
            onValueChangeFinished = {},
            previewTabs = tabs,
            modifier = Modifier.width(360.dp)
        )
    }

    @Test
    fun formaFloatingBarSliderWithoutPreview() = shot("FormaFloatingBarSliderPlain") {
        FormaInteractiveFloatingBarSlider(
            headline = "Bar corner radius",
            supporting = "No preview tabs",
            value = 20f,
            onValueChange = {},
            onValueChangeFinished = {},
            modifier = Modifier.width(360.dp)
        )
    }
}
