/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Gesture behavior that screenshots cannot show: real touch drags on the swipe-to-action box and the
 * overscroll that reorder states request when the dragged item reaches the viewport edge.
 */
@RunWith(RobolectricTestRunner::class)
class FormaGestureTest {

    @get:Rule
    val rule = createComposeRule()

    private val action = FormaSwipeAction(
        icon = Icons.Default.Delete,
        contentDescription = "Delete",
        containerColor = Color.Red,
        contentColor = Color.White
    )

    private fun dp(value: Float): Float = with(rule.density) { value.dp.toPx() }

    /** Drags the box horizontally by [distanceDp] in small steps, so that the touch slop is passed. */
    private fun swipe(distanceDp: Float) {
        rule.onNodeWithTag("swipe").performTouchInput {
            down(center)
            val steps = 10
            repeat(steps) { moveBy(Offset(dp(distanceDp) / steps, 0f)) }
            up()
        }
        rule.waitForIdle()
    }

    private fun setSwipeContent(
        right: FormaSwipeAction? = action,
        left: FormaSwipeAction? = null,
        onRight: () -> Unit = {},
        onLeft: () -> Unit = {}
    ) {
        rule.setContent {
            FormaTheme {
                FormaSwipeToActionBox(
                    modifier = Modifier.testTag("swipe"),
                    swipeRightAction = right,
                    swipeLeftAction = left,
                    onSwipeRight = onRight,
                    onSwipeLeft = onLeft
                ) { Box(Modifier.fillMaxWidth().height(60.dp)) }
            }
        }
    }

    @Test
    fun longSwipeRightTriggersTheRightAction() {
        var right = 0
        setSwipeContent(onRight = { right++ })

        swipe(200f)

        assertEquals(1, right)
    }

    @Test
    fun longSwipeLeftTriggersTheLeftAction() {
        var left = 0
        setSwipeContent(right = null, left = action, onLeft = { left++ })

        swipe(-200f)

        assertEquals(1, left)
    }

    @Test
    fun shortSwipeStaysBelowTheThresholdAndTriggersNothing() {
        var right = 0
        setSwipeContent(onRight = { right++ })

        swipe(25f)

        assertEquals(0, right)
    }

    @Test
    fun swipeTowardsASideWithoutActionTriggersNothing() {
        var right = 0
        var left = 0
        setSwipeContent(onRight = { right++ }, onLeft = { left++ })

        swipe(-200f)

        assertEquals(0, left)
        assertEquals(0, right)
    }

    @Test
    fun columnRequestsScrollingWhenTheDraggedItemReachesTheBottomEdge() {
        val received = mutableListOf<Float>()
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { _, _ -> }
            LaunchedEffect(state) { for (amount in state.scrollChannel) received += amount }
            // Viewport of two items: the third one is not visible, so the drag finds no item to swap with.
            LazyColumn(state = list, modifier = Modifier.height(100.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, dp(60f)))
            state.onDrag(Offset(0f, dp(30f)))
        }
        rule.waitForIdle()

        assertEquals(listOf(dp(30f)), received)
    }

    @Test
    fun columnRequestsScrollingWhenTheDraggedItemReachesTheTopEdge() {
        val received = mutableListOf<Float>()
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { _, _ -> }
            LaunchedEffect(state) { for (amount in state.scrollChannel) received += amount }
            LazyColumn(state = list, modifier = Modifier.height(100.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, dp(10f)))
            state.onDrag(Offset(0f, -dp(30f)))
        }
        rule.waitForIdle()

        assertEquals(listOf(-dp(30f)), received)
    }

    @Test
    fun gridRequestsScrollingWhenTheDraggedItemReachesTheBottomEdge() {
        val received = mutableListOf<Float>()
        lateinit var state: GridDragDropState
        rule.setContent {
            val grid = rememberLazyGridState()
            state = rememberGridDragDropState(grid) { _, _ -> }
            LaunchedEffect(state) { for (amount in state.scrollChannel) received += amount }
            LazyVerticalGrid(columns = GridCells.Fixed(2), state = grid, modifier = Modifier.height(100.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, dp(60f)))
            state.onDrag(Offset(0f, dp(30f)))
        }
        rule.waitForIdle()

        assertTrue("expected a positive overscroll, got $received", received.isNotEmpty() && received.all { it > 0f })
    }

    @Test
    fun noScrollIsRequestedWhileTheDraggedItemStaysInsideTheViewport() {
        val received = mutableListOf<Float>()
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { _, _ -> }
            LaunchedEffect(state) { for (amount in state.scrollChannel) received += amount }
            LazyColumn(state = list, modifier = Modifier.height(100.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, dp(10f)))
            state.onDrag(Offset(0f, dp(10f)))
        }
        rule.waitForIdle()

        assertEquals(emptyList<Float>(), received)
    }

    private companion object {
        const val ItemCount = 6
    }
}
