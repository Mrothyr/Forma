/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaAvatarLogicTest {

    @Test
    fun twoInitialsFromTwoWordsAfterStrippingTitle() {
        assertEquals("JS", contactInitials("Dr. John Smith", useTwo = true))
    }

    @Test
    fun oneInitialUppercased() {
        assertEquals("J", contactInitials("john smith", useTwo = false))
    }

    @Test
    fun singleWordYieldsFirstTwoLetters() {
        assertEquals("JO", contactInitials("john", useTwo = true))
    }

    @Test
    fun hyphenatedWordCountsOnce() {
        assertEquals("MD", contactInitials("Mary-Jane Doe", useTwo = true))
    }

    @Test
    fun namesWithoutLettersGiveNoInitials() {
        assertEquals("", contactInitials("", useTwo = true))
        assertEquals("", contactInitials("+1 555-0123", useTwo = false))
    }

    @Test
    fun hueIndexIsStableAndWithinBuckets() {
        val names = listOf("Alice", "Bob", "", "polygenelubricants", "Ünïcödé 名前")
        for (name in names) {
            val index = formaAvatarHueIndex(name)
            assertTrue("$name -> $index", index in 0 until FormaAvatarDefaults.HueCount)
            assertEquals(index, formaAvatarHueIndex(name))
        }
    }
}
