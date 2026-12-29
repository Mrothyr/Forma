/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.color

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaColorMathTest {

    @Test
    fun harmonizeKeepsHueWhenSourceAndTargetMatch() {
        assertEquals(100f, harmonizeHue(100f, 100f, 15f), 0.001f)
    }

    @Test
    fun harmonizeShiftIsLimitedAndWrapsBelowZero() {
        // Target is exactly opposite: shift is capped at 15 degrees and goes negative past 0.
        assertEquals(345f, harmonizeHue(0f, 180f, 15f), 0.001f)
    }

    @Test
    fun harmonizeMovesHalfwayForNearbyTargets() {
        assertEquals(110f, harmonizeHue(100f, 120f, 15f), 0.001f)
    }

    @Test
    fun toneColorReturnsAnOpaqueColorInRangeForExtremeInput() {
        for (tone in listOf(0f, 10f, 50f, 90f, 100f)) {
            val color = toneColor(tone, chroma = 200f, hueDegrees = 144f)
            assertTrue("tone $tone", color.red in 0f..1f && color.green in 0f..1f && color.blue in 0f..1f)
        }
    }

    @Test
    fun toneColorWithNaNChromaTerminatesAsGray() {
        val color = toneColor(50f, chroma = Float.NaN, hueDegrees = 10f)

        assertEquals(color.red, color.green, 0.01f)
        assertEquals(color.green, color.blue, 0.01f)
    }
}
