/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    @Test
    fun dropdownMenuShowsItemsAndReportsClicks() {
        var clicked = 0
        rule.setContent {
            FormaTheme {
                FormaDropdownMenu(expanded = true, onDismissRequest = {}) {
                    FormaDropdownMenuItem(text = { FormaText(text = "Edit") }, onClick = { clicked++ })
                    FormaDropdownMenuItem(text = { FormaText(text = "Locked") }, onClick = { clicked += 100 }, enabled = false)
                }
            }
        }

        rule.onNodeWithText("Locked").assertIsNotEnabled()
        rule.onNodeWithText("Edit").performClick()

        assertEquals(1, clicked)
    }

    @Test
    fun timePickerReturnsTheInitialTimeOnConfirm() {
        var selected: String? = null
        rule.setContent {
            FormaTheme {
                FormaTimePickerDialog(
                    visible = true,
                    onDismiss = {},
                    onTimeSelected = { selected = it },
                    initialTime = "09:30",
                    is24Hour = true,
                    confirmText = "OK"
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithText("OK").performClick()
        rule.mainClock.advanceTimeBy(DismissWaitMillis)
        rule.waitForIdle()

        assertEquals("09:30", selected)
    }

    @Test
    fun datePickerReturnsTheInitialDateOnConfirm() {
        var selected: String? = null
        rule.setContent {
            FormaTheme {
                FormaDatePickerDialog(
                    visible = true,
                    onDismiss = {},
                    onDateSelected = { selected = it },
                    initialDate = "2025-01-15",
                    confirmText = "OK"
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithText("OK").performClick()
        rule.waitForIdle()

        assertEquals("2025-01-15", selected)
    }

    @Test
    fun numberPickerReportsTheTappedNumber() {
        var selected: String? = null
        rule.setContent {
            FormaTheme {
                FormaNumberPickerDialog(
                    numbers = listOf("+49 170 1", "+49 30 2"),
                    onDismissRequest = {},
                    onNumberSelected = { selected = it }
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithText("+49 30 2").performClick()
        rule.mainClock.advanceTimeBy(DismissWaitMillis)
        rule.waitForIdle()

        assertEquals("+49 30 2", selected)
    }

    private companion object {
        /** Longer than the exit animation of the dialog at the default time scale. */
        const val DismissWaitMillis = 1_000L
    }
}
