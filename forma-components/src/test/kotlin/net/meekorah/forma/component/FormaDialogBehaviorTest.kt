/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import net.meekorah.forma.FormaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Behavior of the dialog window that screenshots cannot show. */
@RunWith(RobolectricTestRunner::class)
class FormaDialogBehaviorTest {

    @get:Rule
    val rule = createComposeRule()

    /**
     * The dismiss click layer must not be an ancestor of the dialog pane: Compose cannot merge the
     * semantics of a clickable node that contains a pane title and throws, which would also crash
     * accessibility services such as TalkBack.
     */
    @Test
    fun dialogWithTitleHasMergeableSemantics() {
        rule.setContent {
            FormaTheme { FormaDialog(onDismissRequest = {}, title = "Title") { Box {} } }
        }
        rule.waitForIdle()

        rule.onNode(isDialog()).assertExists()
    }

    @Test
    fun clickOnScrimDismissesOnce() {
        var dismissCount = 0
        rule.setContent {
            FormaTheme { FormaDialog(onDismissRequest = { dismissCount++ }, title = "Title") { Box {} } }
        }
        rule.waitForIdle()

        rule.onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        rule.mainClock.advanceTimeBy(DismissWaitMillis)
        rule.waitForIdle()

        assertEquals(1, dismissCount)
    }

    private companion object {
        /** Longer than the exit animation of the dialog at the default time scale. */
        const val DismissWaitMillis = 1_000L
    }
}
