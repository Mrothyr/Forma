/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.provider

import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.toJson
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class FormaThemeProviderTest {

    private lateinit var context: Context

    @Before
    fun registerProvider() {
        context = RuntimeEnvironment.getApplication()
        Robolectric.buildContentProvider(FormaThemeProvider::class.java).create(FormaThemeContract.AUTHORITY)
    }

    private fun update(json: String): Int {
        val values = ContentValues().apply { put(FormaThemeContract.COLUMN_CONFIG_JSON, json) }
        return context.contentResolver.update(FormaThemeContract.CONFIG_URI, values, null, null)
    }

    private fun configVersion(): Long =
        context.contentResolver.query(FormaThemeContract.CONFIG_URI, null, null, null, null)!!.use {
            it.moveToFirst()
            it.getLong(it.getColumnIndexOrThrow(FormaThemeContract.COLUMN_CONFIG_VERSION))
        }

    @Test
    fun withoutStoredConfigThePlayfulPresetIsServed() {
        val config = FormaThemeClient.queryConfig(context, fallback = FormaConfigSnapshot())

        assertEquals(FormaPresets.Playful, config)
    }

    @Test
    fun validUpdateIsStoredAndServedAndRaisesTheVersion() {
        val new = FormaConfigSnapshot(density = FormaDensity.Compact, cardRoundness = 12, fontScale = 1.1f)

        assertTrue(FormaThemeClient.updateConfig(context, new))

        assertEquals(new, FormaThemeClient.queryConfig(context, fallback = FormaConfigSnapshot()))
        assertEquals(1L, configVersion())
    }

    @Test
    fun updateNotifiesObservers() {
        var notified = 0
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                notified++
            }
        }
        context.contentResolver.registerContentObserver(FormaThemeContract.CONFIG_URI, false, observer)

        update(FormaConfigSnapshot().toJson())
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue("observer was not notified", notified > 0)
    }

    @Test
    fun malformedJsonIsRejectedAndLeavesTheConfigUnchanged() {
        val stored = FormaConfigSnapshot(density = FormaDensity.Comfortable)
        update(stored.toJson())

        assertEquals(0, update("{ not json"))

        assertEquals(stored, FormaThemeClient.queryConfig(context, fallback = FormaConfigSnapshot()))
        assertEquals(1L, configVersion())
    }

    @Test
    fun outOfRangeValuesAreRejected() {
        assertEquals(0, update(FormaConfigSnapshot(cardRoundness = 4).toJson()))
        assertEquals(0, update(FormaConfigSnapshot(cardRoundness = 33).toJson()))
        assertEquals(0, update(FormaConfigSnapshot(fontScale = 0f).toJson()))
        assertEquals(0, update(FormaConfigSnapshot(fontScale = 2.5f).toJson()))
        assertEquals(0L, configVersion())
    }

    @Test
    fun boundaryValuesAreAccepted() {
        assertEquals(1, update(FormaConfigSnapshot(cardRoundness = 5, fontScale = 0.5f).toJson()))
        assertEquals(1, update(FormaConfigSnapshot(cardRoundness = 32, fontScale = 2.0f).toJson()))
    }

    @Test
    fun configFromANewerFormaVersionIsAccepted() {
        assertEquals(1, update("""{"density":"Compact","fieldFromTheFuture":1,"paletteStyle":"unknown_style"}"""))

        val config = FormaThemeClient.queryConfig(context, fallback = FormaConfigSnapshot())
        assertEquals(FormaDensity.Compact, config.density)
    }

    @Test
    fun providerIsReportedAsAvailable() {
        assertTrue(FormaThemeClient.isProviderAvailable(context))
    }
}

/** Without any registered provider every client call must degrade to its fallback. */
@RunWith(RobolectricTestRunner::class)
class FormaThemeClientWithoutProviderTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun queryReturnsTheFallback() {
        val fallback = FormaConfigSnapshot(density = FormaDensity.Compact)

        assertEquals(fallback, FormaThemeClient.queryConfig(context, fallback))
    }

    @Test
    fun providerIsReportedAsUnavailable() {
        assertFalse(FormaThemeClient.isProviderAvailable(context))
    }
}
