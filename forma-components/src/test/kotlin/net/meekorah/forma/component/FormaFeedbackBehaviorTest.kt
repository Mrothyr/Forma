/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Behavior of tooltip, pull-to-refresh, snackbar and overlay that screenshots cannot show. */
@RunWith(RobolectricTestRunner::class)
class FormaFeedbackBehaviorTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun tooltipAppearsOnLongPress() {
        rule.setContent {
            FormaTheme {
                FormaTooltip(text = "Mark as favorite") {
                    FormaIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite", modifier = Modifier.testTag("anchor"))
                }
            }
        }

        rule.onNodeWithTag("anchor").performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText("Mark as favorite").assertIsDisplayed()
    }

    @Test
    fun pullDownRequestsARefresh() {
        var refreshes = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            FormaTheme {
                var refreshing by remember { mutableStateOf(false) }
                FormaPullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = {
                        refreshes++
                        refreshing = true
                    },
                    modifier = Modifier.fillMaxSize().testTag("refresh")
                ) {
                    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Box(modifier = Modifier.height(2000.dp))
                    }
                }
            }
        }

        rule.onNodeWithTag("refresh").performTouchInput { swipeDown() }
        rule.mainClock.advanceTimeBy(1_000L)

        assertEquals(1, refreshes)
    }

    @Test
    fun snackbarReportsThePressedAction() {
        var result: FormaSnackbarResult? = null
        rule.setContent {
            FormaTheme {
                val hostState = rememberFormaSnackbarHostState()
                LaunchedEffect(Unit) { result = hostState.showSnackbar("Message sent", actionLabel = "Undo") }
                FormaSnackbarHost(hostState = hostState)
            }
        }

        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()

        assertEquals(FormaSnackbarResult.ActionPerformed, result)
    }

    @Test
    fun snackbarWithoutActionTimesOutAsDismissed() {
        var result: FormaSnackbarResult? = null
        rule.setContent {
            FormaTheme {
                val hostState = rememberFormaSnackbarHostState()
                LaunchedEffect(Unit) { result = hostState.showSnackbar("Message sent") }
                FormaSnackbarHost(hostState = hostState)
            }
        }

        rule.mainClock.advanceTimeBy(10_000L)
        rule.waitForIdle()

        assertEquals(FormaSnackbarResult.Dismissed, result)
    }

    @Test
    fun immersiveOverlayTurnsOnOverlayModeAndLightContent() {
        var overlayMode = false
        var contentColor = Color.Unspecified
        rule.setContent {
            FormaTheme {
                FormaImmersiveOverlay {
                    overlayMode = net.meekorah.forma.LocalFormaOverlayMode.current
                    contentColor = androidx.compose.material3.LocalContentColor.current
                    Box(modifier = Modifier.size(1.dp))
                }
            }
        }

        assertTrue(overlayMode)
        assertEquals(Color.White, contentColor)
    }
}
