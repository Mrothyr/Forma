/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import net.meekorah.forma.FormaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Accessibility behavior that screenshots cannot show: TalkBack actions, slider semantics, touch targets. */
@RunWith(RobolectricTestRunner::class)
class FormaAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private val deleteAction = FormaSwipeAction(
        icon = Icons.Default.Delete,
        contentDescription = "Delete",
        containerColor = Color.Red,
        contentColor = Color.White
    )

    @Test
    fun swipeToActionOffersTheSwipeActionsAsAccessibilityActions() {
        var swiped = 0
        rule.setContent {
            FormaTheme {
                FormaSwipeToActionBox(
                    modifier = Modifier.testTag("swipe"),
                    swipeRightAction = deleteAction,
                    onSwipeRight = { swiped++ }
                ) { FormaText(text = "Entry") }
            }
        }

        val actions = rule.onNodeWithTag("swipe").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        rule.runOnUiThread { actions.first { it.label == "Delete" }.action() }

        assertEquals(1, swiped)
    }

    @Test
    fun swipeToDismissOffersTheDismissActionAsAccessibilityAction() {
        var direction: FormaSwipeDirection? = null
        rule.setContent {
            FormaTheme {
                FormaSwipeToDismissBox(
                    onDismiss = { direction = it },
                    modifier = Modifier.testTag("dismiss"),
                    endToStartAction = deleteAction
                ) { FormaText(text = "Entry") }
            }
        }

        val actions = rule.onNodeWithTag("dismiss").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        rule.runOnUiThread { actions.first { it.label == "Delete" }.action() }

        assertEquals(FormaSwipeDirection.EndToStart, direction)
    }

    @Test
    fun wavySliderExposesValueAndAcceptsProgressFromAccessibilityServices() {
        var value = 0.25f
        rule.setContent {
            FormaTheme {
                FormaWavySlider(value = value, onValueChange = { value = it }, modifier = Modifier.testTag("wavy"))
            }
        }

        val config = rule.onNodeWithTag("wavy").fetchSemanticsNode().config
        assertEquals(0.25f, config[SemanticsProperties.ProgressBarRangeInfo].current, 0.001f)
        val setProgress = config[SemanticsActions.SetProgress].action
        assertNotNull(setProgress)
        rule.runOnUiThread { setProgress?.invoke(0.75f) }

        assertEquals(0.75f, value, 0.001f)
    }

    @Test
    fun topBarIconButtonHasATouchTargetOfAtLeast48dp() {
        rule.setContent {
            FormaTheme {
                FormaTopBarIconButton(onClick = {}, icon = Icons.Default.Search, contentDescription = "Search")
            }
        }

        rule.onNodeWithContentDescription("Search").assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun dialogCloseButtonHasATouchTargetOfAtLeast48dp() {
        var dismissed = 0
        rule.setContent {
            FormaTheme {
                FormaDialog(onDismissRequest = { dismissed++ }, title = "Title", closeLabel = "Close") { }
            }
        }

        rule.onNodeWithContentDescription("Close").assertTouchHeightIsEqualTo(48.dp).assertTouchWidthIsEqualTo(48.dp)
    }

    @Test
    fun alphabetSideBarLettersAreButtonsForAccessibilityServices() {
        val selected = mutableListOf<Char>()
        rule.setContent {
            FormaTheme {
                FormaAlphabetSideBar(
                    alphabet = listOf('A', 'B', 'C'),
                    selectedChar = null,
                    onLetterSelected = { selected += it },
                    onDragEnd = {}
                )
            }
        }

        rule.onNodeWithContentDescription("B").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf('B'), selected)
    }

    @Test
    fun alphabetSideBarTouchAreaIsAtLeast48dpWide() {
        rule.setContent {
            FormaTheme {
                FormaAlphabetSideBar(
                    alphabet = listOf('A', 'B', 'C'),
                    selectedChar = null,
                    modifier = Modifier.testTag("sidebar"),
                    onLetterSelected = {},
                    onDragEnd = {}
                )
            }
        }

        rule.onNodeWithTag("sidebar").assertTouchWidthIsEqualTo(48.dp)
    }
}
