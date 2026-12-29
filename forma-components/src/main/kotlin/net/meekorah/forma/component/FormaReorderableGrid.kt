/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.channels.Channel

/** Creates and remembers a [GridDragDropState] for drag-and-drop reordering in a [LazyGridState]. */
@Composable
fun rememberGridDragDropState(
    gridState: LazyGridState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
): GridDragDropState {
    val currentOnMove by rememberUpdatedState(onMove)
    return remember(gridState) {
        GridDragDropState(state = gridState, onMove = { from, to -> currentOnMove(from, to) })
    }
}

/** Manages drag-and-drop state (position, offset, auto-scroll) for a lazy grid. */
class GridDragDropState internal constructor(
    private val state: LazyGridState,
    private val onMove: (Int, Int) -> Unit
) {
    /** Index of the item currently being dragged, or `null`. */
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    /** Emits the overscroll in pixels when the dragged item reaches the viewport edge; the host scrolls the list. */
    val scrollChannel = Channel<Float>()

    private var draggingItemDraggedDelta by mutableStateOf(Offset.Zero)
    private var draggingItemInitialOffset by mutableStateOf(Offset.Zero)

    /** Offset of the dragged item relative to its current layout position, for drawing it under the finger. */
    val draggingItemOffset: Offset
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - item.offset.toOffset()
        } ?: Offset.Zero

    private val draggingItemLayoutInfo: LazyGridItemInfo?
        get() = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggingItemIndex }

    /** Starts dragging the item at [offset] (position in the list). */
    fun onDragStart(offset: Offset) {
        state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            offset.x.toInt() in item.offset.x until (item.offset.x + item.size.width) &&
                offset.y.toInt() in item.offset.y until (item.offset.y + item.size.height)
        }?.also {
            draggingItemIndex = it.index
            draggingItemInitialOffset = it.offset.toOffset()
        }
    }

    /** Ends or cancels the drag. */
    fun onDragInterrupted() {
        draggingItemIndex = null
        draggingItemDraggedDelta = Offset.Zero
        draggingItemInitialOffset = Offset.Zero
    }

    /** Moves the dragged item by [offset] and reorders when it crosses another item. */
    fun onDrag(offset: Offset) {
        draggingItemDraggedDelta += offset

        val draggingItem = draggingItemLayoutInfo ?: return
        val startOffset = draggingItemInitialOffset + draggingItemDraggedDelta
        val endOffset = startOffset + Offset(
            draggingItem.size.width.toFloat(),
            draggingItem.size.height.toFloat()
        )
        val middleOffset = (startOffset + endOffset) / 2f

        val targetItem = state.layoutInfo.visibleItemsInfo.find { item ->
            middleOffset.x.toInt() in item.offset.x until (item.offset.x + item.size.width) &&
                middleOffset.y.toInt() in item.offset.y until (item.offset.y + item.size.height) &&
                draggingItem.index != item.index
        }

        if (targetItem != null) {
            onMove(draggingItem.index, targetItem.index)
            draggingItemIndex = targetItem.index
        } else {
            val overscroll = when {
                draggingItemDraggedDelta.y < 0 ->
                    (startOffset.y - state.layoutInfo.viewportStartOffset).coerceAtMost(0f)
                draggingItemDraggedDelta.y > 0 ->
                    (endOffset.y - state.layoutInfo.viewportEndOffset).coerceAtLeast(0f)
                else -> 0f
            }
            if (overscroll != 0f) scrollChannel.trySend(overscroll)
        }
    }

    private fun androidx.compose.ui.unit.IntOffset.toOffset() = Offset(x.toFloat(), y.toFloat())
}

/** Creates and remembers a [RowDragDropState] for horizontal drag-and-drop reordering. */
@Composable
fun rememberRowDragDropState(
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
): RowDragDropState {
    val currentOnMove by rememberUpdatedState(onMove)
    return remember(lazyListState) {
        RowDragDropState(state = lazyListState, onMove = { from, to -> currentOnMove(from, to) })
    }
}

/** Manages horizontal drag-and-drop state for a lazy row, with auto-scroll at the edges. */
class RowDragDropState internal constructor(
    state: androidx.compose.foundation.lazy.LazyListState,
    onMove: (Int, Int) -> Unit
) {
    private val engine = LazyListReorderEngine(state, onMove, vertical = false)

    /** Index of the item currently being dragged, or `null`. */
    val draggingItemIndex: Int? get() = engine.draggingItemIndex

    /** Emits the overscroll in pixels when the dragged item reaches the viewport edge; the host scrolls the list. */
    val scrollChannel: Channel<Float> get() = engine.scrollChannel

    /** Offset of the dragged item relative to its current layout position, for drawing it under the finger. */
    val draggingItemOffset: Offset get() = engine.draggingItemOffset

    /** Starts dragging the item at [offset] (position in the list). */
    fun onDragStart(offset: Offset) = engine.onDragStart(offset)

    /** Ends or cancels the drag. */
    fun onDragInterrupted() = engine.onDragInterrupted()

    /** Moves the dragged item by [offset] and reorders when it crosses another item. */
    fun onDrag(offset: Offset) = engine.onDrag(offset)
}

/** Creates and remembers a [ColumnDragDropState] for vertical drag-and-drop reordering. */
@Composable
fun rememberColumnDragDropState(
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
): ColumnDragDropState {
    val currentOnMove by rememberUpdatedState(onMove)
    return remember(lazyListState) {
        ColumnDragDropState(state = lazyListState, onMove = { from, to -> currentOnMove(from, to) })
    }
}

/** Manages vertical drag-and-drop state for a lazy column with auto-scroll at edges. */
class ColumnDragDropState internal constructor(
    state: androidx.compose.foundation.lazy.LazyListState,
    onMove: (Int, Int) -> Unit
) {
    private val engine = LazyListReorderEngine(state, onMove, vertical = true)

    /** Index of the item currently being dragged, or `null`. */
    val draggingItemIndex: Int? get() = engine.draggingItemIndex

    /** Emits the overscroll in pixels when the dragged item reaches the viewport edge; the host scrolls the list. */
    val scrollChannel: Channel<Float> get() = engine.scrollChannel

    /** Offset of the dragged item relative to its current layout position, for drawing it under the finger. */
    val draggingItemOffset: Offset get() = engine.draggingItemOffset

    /** Starts dragging the item at [offset] (position in the list). */
    fun onDragStart(offset: Offset) = engine.onDragStart(offset)

    /** Ends or cancels the drag. */
    fun onDragInterrupted() = engine.onDragInterrupted()

    /** Moves the dragged item by [offset] and reorders when it crosses another item. */
    fun onDrag(offset: Offset) = engine.onDrag(offset)
}

/** Shared reorder logic of [RowDragDropState] and [ColumnDragDropState]; only the scroll axis differs. */
internal class LazyListReorderEngine(
    private val state: androidx.compose.foundation.lazy.LazyListState,
    private val onMove: (Int, Int) -> Unit,
    private val vertical: Boolean
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    val scrollChannel = Channel<Float>()

    private var draggingItemDraggedDelta by mutableStateOf(Offset.Zero)
    private var draggingItemInitialOffset by mutableStateOf(Offset.Zero)

    private val Offset.main: Float get() = if (vertical) y else x

    private fun alongAxis(value: Float): Offset = if (vertical) Offset(0f, value) else Offset(value, 0f)

    private val draggingItemLayoutInfo: androidx.compose.foundation.lazy.LazyListItemInfo?
        get() = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggingItemIndex }

    val draggingItemOffset: Offset
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - alongAxis(item.offset.toFloat())
        } ?: Offset.Zero

    fun onDragStart(offset: Offset) {
        state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            offset.main.toInt() in item.offset until (item.offset + item.size)
        }?.also {
            draggingItemIndex = it.index
            draggingItemInitialOffset = alongAxis(it.offset.toFloat())
        }
    }

    fun onDragInterrupted() {
        draggingItemIndex = null
        draggingItemDraggedDelta = Offset.Zero
        draggingItemInitialOffset = Offset.Zero
    }

    fun onDrag(offset: Offset) {
        draggingItemDraggedDelta += offset

        val draggingItem = draggingItemLayoutInfo ?: return
        val start = (draggingItemInitialOffset + draggingItemDraggedDelta).main
        val middle = start + (draggingItem.size / 2f)

        val targetItem = state.layoutInfo.visibleItemsInfo.find { item ->
            middle.toInt() in item.offset until (item.offset + item.size) &&
                draggingItem.index != item.index
        }

        if (targetItem != null) {
            onMove(draggingItem.index, targetItem.index)
            draggingItemIndex = targetItem.index
            return
        }
        val dragged = draggingItemDraggedDelta.main
        val overscroll = when {
            dragged < 0 -> (start - state.layoutInfo.viewportStartOffset).coerceAtMost(0f)
            dragged > 0 -> ((start + draggingItem.size) - state.layoutInfo.viewportEndOffset).coerceAtLeast(0f)
            else -> 0f
        }
        if (overscroll != 0f) scrollChannel.trySend(overscroll)
    }
}
