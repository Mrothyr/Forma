/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import net.meekorah.forma.FormaColorMode
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaTheme
import org.junit.Rule
import org.robolectric.annotation.GraphicsMode

/**
 * Abstract base for Forma screenshot tests.
 *
 * Provides a [composeTestRule], helpers to build [FormaConfigSnapshot]s for each
 * test permutation, and a [captureFormaScreenshot] wrapper that sets up [FormaTheme]
 * and captures via Roborazzi.
 */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class FormaScreenshotTestBase {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Fixed ARGB seed so screenshots are deterministic across machines. */
    protected val testSeedColor: Int = 0xFF0061A4.toInt()

    enum class TestColorMode { Light, Dark, Amoled }

    /**
     * Builds a [FormaConfigSnapshot] for the given test parameters.
     */
    protected fun testConfig(
        frameStyle: FormaFrameStyle = FormaFrameStyle.Card,
        density: FormaDensity = FormaDensity.Standard,
        colorMode: TestColorMode = TestColorMode.Light
    ): FormaConfigSnapshot = FormaConfigSnapshot(
        colorMode = when (colorMode) {
            TestColorMode.Light -> FormaColorMode.LIGHT
            TestColorMode.Dark -> FormaColorMode.DARK
            TestColorMode.Amoled -> FormaColorMode.DARK
        },
        amoledMode = colorMode == TestColorMode.Amoled,
        useDynamicColor = false,
        customSeedColor = testSeedColor,
        groupFrameStyle = frameStyle,
        density = density
    )

    /**
     * Wraps [content] in [FormaTheme] with the given [config] and captures a screenshot
     * saved to `src/test/screenshots/[name].png`.
     */
    protected fun captureFormaScreenshot(
        name: String,
        config: FormaConfigSnapshot,
        content: @Composable () -> Unit
    ) {
        composeTestRule.setContent {
            FormaTheme(config = config) {
                // Theme background and content color, as a real screen would provide them.
                Surface(color = FormaDesign.colorScheme.surface) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        content()
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage(
            filePath = "src/test/screenshots/$name.png"
        )
    }

    /** Builds a human-readable suffix like "Card_Standard_Light". */
    protected fun permutationName(
        frameStyle: FormaFrameStyle,
        density: FormaDensity,
        colorMode: TestColorMode
    ): String = "${frameStyle.name}_${density.name}_${colorMode.name}"

    /** Builds a human-readable suffix like "Light" for reduced matrix tests. */
    protected fun colorModeName(colorMode: TestColorMode): String = colorMode.name
}
