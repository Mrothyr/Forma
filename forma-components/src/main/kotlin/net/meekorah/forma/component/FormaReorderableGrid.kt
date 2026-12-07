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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel

/** Creates and remembers a [GridDragDropState] for drag-and-drop reordering in a [LazyGridState]. */
@Composable
fun rememberGridDragDropState(
    gridState: LazyGridState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
): GridDragDropState {
    val scope = rememberCoroutineScope()
    return remember(gridState) {
        GridDragDropState(state = gridState, scope = scope, onMove = onMove)
    }
}

/** Manages drag-and-drop state (position, offset, auto-scroll) for a lazy grid. */
class GridDragDropState internal constructor(
    private val state: LazyGridState,
    private val scope: CoroutineScope,
    private val onMove: (Int, Int) -> Unit
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    val scrollChannel = Channel<Float>()

    private var draggingItemDraggedDelta by mutableStateOf(Offset.Zero)
    private var draggingItemInitialOffset by mutableStateOf(Offset.Zero)

    val draggingItemOffset: Offset
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - item.offset.toOffset()
        } ?: Offset.Zero

    private val draggingItemLayoutInfo: LazyGridItemInfo?
        get() = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggingItemIndex }

    fun onDragStart(offset: Offset) {
        state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            offset.x.toInt() in item.offset.x..(item.offset.x + item.size.width) &&
                offset.y.toInt() in item.offset.y..(item.offset.y + item.size.height)
        }?.also {
            draggingItemIndex = it.index
            draggingItemInitialOffset = it.offset.toOffset()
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
        val startOffset = draggingItemInitialOffset + draggingItemDraggedDelta
        val endOffset = startOffset + Offset(
            draggingItem.size.width.toFloat(),
            draggingItem.size.height.toFloat()
        )
        val middleOffset = (startOffset + endOffset) / 2f

        val targetItem = state.layoutInfo.visibleItemsInfo.find { item ->
            middleOffset.x.toInt() in item.offset.x..(item.offset.x + item.size.width) &&
                middleOffset.y.toInt() in item.offset.y..(item.offset.y + item.size.height) &&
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
    val scope = rememberCoroutineScope()
    return remember(lazyListState) {
        RowDragDropState(state = lazyListState, scope = scope, onMove = onMove)
    }
}

/** Manages horizontal drag-and-drop state for a lazy row. */
class RowDragDropState internal constructor(
    private val state: androidx.compose.foundation.lazy.LazyListState,
    private val scope: CoroutineScope,
    private val onMove: (Int, Int) -> Unit
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    val scrollChannel = Channel<Float>()

    private var draggingItemDraggedDelta by mutableStateOf(Offset.Zero)
    private var draggingItemInitialOffset by mutableStateOf(Offset.Zero)

    val draggingItemOffset: Offset
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - Offset(item.offset.toFloat(), 0f)
        } ?: Offset.Zero

    private val draggingItemLayoutInfo: androidx.compose.foundation.lazy.LazyListItemInfo?
        get() = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggingItemIndex }

    fun onDragStart(offset: Offset) {
        state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            offset.x.toInt() in item.offset..(item.offset + item.size)
        }?.also {
            draggingItemIndex = it.index
            draggingItemInitialOffset = Offset(it.offset.toFloat(), 0f)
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
        val startOffset = draggingItemInitialOffset + draggingItemDraggedDelta
        val middleX = startOffset.x + (draggingItem.size / 2f)

        val targetItem = state.layoutInfo.visibleItemsInfo.find { item ->
            middleX.toInt() in item.offset..(item.offset + item.size) &&
                draggingItem.index != item.index
        }

        if (targetItem != null) {
            onMove(draggingItem.index, targetItem.index)
            draggingItemIndex = targetItem.index
        }
    }
}

/** Creates and remembers a [ColumnDragDropState] for vertical drag-and-drop reordering. */
@Composable
fun rememberColumnDragDropState(
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
): ColumnDragDropState {
    val scope = rememberCoroutineScope()
    return remember(lazyListState) {
        ColumnDragDropState(state = lazyListState, scope = scope, onMove = onMove)
    }
}

/** Manages vertical drag-and-drop state for a lazy column with auto-scroll at edges. */
class ColumnDragDropState internal constructor(
    private val state: androidx.compose.foundation.lazy.LazyListState,
    private val scope: CoroutineScope,
    private val onMove: (Int, Int) -> Unit
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    val scrollChannel = Channel<Float>()

    private var draggingItemDraggedDelta by mutableStateOf(Offset.Zero)
    private var draggingItemInitialOffset by mutableStateOf(Offset.Zero)

    val draggingItemOffset: Offset
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - Offset(0f, item.offset.toFloat())
        } ?: Offset.Zero

    private val draggingItemLayoutInfo: androidx.compose.foundation.lazy.LazyListItemInfo?
        get() = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggingItemIndex }

    fun onDragStart(offset: Offset) {
        state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            offset.y.toInt() in item.offset..(item.offset + item.size)
        }?.also {
            draggingItemIndex = it.index
            draggingItemInitialOffset = Offset(0f, it.offset.toFloat())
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
        val startOffset = draggingItemInitialOffset + draggingItemDraggedDelta
        val middleY = startOffset.y + (draggingItem.size / 2f)

        val targetItem = state.layoutInfo.visibleItemsInfo.find { item ->
            middleY.toInt() in item.offset..(item.offset + item.size) &&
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
                    ((startOffset.y + draggingItem.size) - state.layoutInfo.viewportEndOffset).coerceAtLeast(0f)
                else -> 0f
            }
            if (overscroll != 0f) scrollChannel.trySend(overscroll)
        }
    }
}
