/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Drag-and-drop reorder logic of the column, row and grid states, driven without touch gestures. */
@RunWith(RobolectricTestRunner::class)
class FormaReorderStateTest {

    @get:Rule
    val rule = createComposeRule()

    private val moves = mutableListOf<Pair<Int, Int>>()

    /** Size of one item in pixels (50 dp). */
    private val itemPx: Float get() = with(rule.density) { 50.dp.toPx() }

    @Test
    fun columnMovesTheItemOverItsNeighbour() {
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { from, to -> moves += from to to }
            LazyColumn(state = list, modifier = Modifier.height(300.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, 10f))
            state.onDrag(Offset(0f, itemPx * 1.2f))
        }

        assertEquals(listOf(0 to 1), moves)
        assertEquals(1, state.draggingItemIndex)
    }

    @Test
    fun columnIgnoresSmallDragsAndResetsOnInterrupt() {
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { from, to -> moves += from to to }
            LazyColumn(state = list, modifier = Modifier.height(300.dp)) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, 10f))
            state.onDrag(Offset(0f, itemPx * 0.2f))
        }
        assertEquals(emptyList<Pair<Int, Int>>(), moves)
        assertEquals(0, state.draggingItemIndex)

        rule.runOnIdle { state.onDragInterrupted() }
        assertNull(state.draggingItemIndex)
        assertEquals(Offset.Zero, state.draggingItemOffset)
    }

    @Test
    fun dragStartOutsideAnyItemDoesNothing() {
        lateinit var state: ColumnDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberColumnDragDropState(list) { from, to -> moves += from to to }
            LazyColumn(state = list, modifier = Modifier.height(300.dp)) {
                items(2) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle { state.onDragStart(Offset(10f, itemPx * 4)) }

        assertNull(state.draggingItemIndex)
    }

    @Test
    fun rowMovesTheItemOverItsNeighbour() {
        lateinit var state: RowDragDropState
        rule.setContent {
            val list = rememberLazyListState()
            state = rememberRowDragDropState(list) { from, to -> moves += from to to }
            LazyRow(state = list, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                items(ItemCount) { Box(Modifier.width(50.dp).fillMaxHeight()) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, 10f))
            state.onDrag(Offset(itemPx * 1.2f, 0f))
        }

        assertEquals(listOf(0 to 1), moves)
        assertEquals(1, state.draggingItemIndex)
    }

    @Test
    fun gridMovesTheItemToTheCellBelow() {
        lateinit var state: GridDragDropState
        rule.setContent {
            val grid = rememberLazyGridState()
            state = rememberGridDragDropState(grid) { from, to -> moves += from to to }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = grid,
                modifier = Modifier.height(300.dp)
            ) {
                items(ItemCount) { Box(Modifier.fillMaxWidth().height(50.dp)) }
            }
        }

        rule.runOnIdle {
            state.onDragStart(Offset(10f, 10f))
            state.onDrag(Offset(0f, itemPx * 1.2f))
        }

        // Two columns: the cell below item 0 is item 2.
        assertEquals(listOf(0 to 2), moves)
        assertEquals(2, state.draggingItemIndex)
    }

    private companion object {
        const val ItemCount = 6
    }
}
