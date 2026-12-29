/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import org.junit.Assert.assertEquals
import org.junit.Test

class FormaPaletteStyleTest {

    @Test
    fun hueWithoutShiftOrAnchorIsUnchanged() {
        assertEquals(350f, FormaPaletteStyle.TonalSpot.resolveHue(350f), 0.001f)
    }

    @Test
    fun negativeShiftWrapsAroundZero() {
        // FruitSalad shifts by -18 degrees.
        assertEquals(352f, FormaPaletteStyle.FruitSalad.resolveHue(10f), 0.001f)
    }

    @Test
    fun anchoredStylePullsTheHueTowardTheAnchor() {
        // BigClock: anchor 225, weight 0.55, seed 0: shortest way is -135 degrees.
        assertEquals(285.75f, FormaPaletteStyle.BigClock.resolveHue(0f), 0.001f)
    }

    @Test
    fun resolvedHueStaysWithinOneTurn() {
        for (style in FormaPaletteStyle.entries) {
            for (seed in listOf(0f, 90f, 180f, 270f, 359f)) {
                val hue = style.resolveHue(seed)
                assertEquals("/", hue, hue.coerceIn(0f, 360f), 0f)
            }
        }
    }

    @Test
    fun lookupByIdFallsBackToTonalSpot() {
        assertEquals(FormaPaletteStyle.Candy, formaPaletteStyleFromId("candy"))
        assertEquals(FormaPaletteStyle.TonalSpot, formaPaletteStyleFromId("nope"))
        assertEquals(FormaPaletteStyle.TonalSpot, formaPaletteStyleFromId(null))
    }
}
