/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaLoadingScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    @Test
    fun formaLoadingIndicator() {
        val config = testConfig(colorMode = colorMode)
        val name = "FormaLoadingIndicator_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, config) {
            FormaLoadingIndicatorView()
        }
    }

    @Test
    fun formaContainedLoadingIndicator() {
        val config = testConfig(colorMode = colorMode)
        val name = "FormaContainedLoadingIndicator_${colorModeName(colorMode)}"
        captureFormaScreenshot(name, config) {
            FormaContainedLoadingIndicatorView()
        }
    }
}
