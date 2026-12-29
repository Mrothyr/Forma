/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class FormaConfigSnapshotTest {

    @Test
    fun jsonRoundTripKeepsAllValues() {
        val original = FormaPresets.Playful.copy(customSeedColor = 0xFF123456.toInt(), fontScale = 1.2f)

        val restored = FormaConfigSnapshot.fromJson(original.toJson())

        assertEquals(original, restored)
    }

    @Test
    fun defaultSnapshotIsEncodedWithoutFields() {
        assertEquals("{}", FormaConfigSnapshot().toJson())
    }

    @Test
    fun unknownKeysAreIgnored() {
        val restored = FormaConfigSnapshot.fromJson("""{"density":"Compact","fieldFromNewerForma":42}""")

        assertEquals(FormaDensity.Compact, restored.density)
    }

    @Test
    fun unknownEnumValueFallsBackToDefault() {
        val restored = FormaConfigSnapshot.fromJson("""{"density":"Gigantic","colorMode":"DARK"}""")

        assertEquals(FormaDefaults.density, restored.density)
        assertEquals(FormaColorMode.DARK, restored.colorMode)
    }

    @Test
    fun toSnapshotCopiesAForeignConfigAndReusesASnapshot() {
        val snapshot = FormaDefaults.toSnapshot()

        assertEquals(FormaConfigSnapshot(), snapshot)
        assertSame(snapshot, snapshot.toSnapshot())
    }
}
