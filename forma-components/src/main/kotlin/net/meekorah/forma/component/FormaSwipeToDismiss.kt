/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

/** Direction in which an item was swiped away. */
enum class FormaSwipeDirection {
    /** Swiped from the start edge toward the end (left to right in LTR layouts). */
    StartToEnd,

    /** Swiped from the end edge toward the start (right to left in LTR layouts). */
    EndToStart
}

/**
 * Container whose [content] can be swiped out of the list, e.g. to delete an entry.
 *
 * Unlike [FormaSwipeToActionBox], which snaps back after triggering an action, the item stays dismissed:
 * the host must remove it from its data in [onDismiss], otherwise it stays hidden. Colors and icon
 * revealed behind the item come from [FormaSwipeAction].
 *
 * @param onDismiss Called once the item was swiped away, with the direction.
 * @param modifier Modifier applied to the container.
 * @param enabled Whether swiping is possible.
 * @param startToEndAction Appearance of the background while swiping from start to end; `null` disables this direction.
 * @param endToStartAction Appearance of the background while swiping from end to start; `null` disables this direction.
 * @param content The swipeable content.
 */
@Composable
fun FormaSwipeToDismissBox(
    onDismiss: (FormaSwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    startToEndAction: FormaSwipeAction? = null,
    endToStartAction: FormaSwipeAction? = null,
    content: @Composable () -> Unit
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> currentOnDismiss(FormaSwipeDirection.StartToEnd)
                SwipeToDismissBoxValue.EndToStart -> currentOnDismiss(FormaSwipeDirection.EndToStart)
                SwipeToDismissBoxValue.Settled -> Unit
            }
            true
        }
    )

    // Swiping is not possible with TalkBack: offer the same actions as accessibility actions.
    val accessibilityActions = listOfNotNull(
        startToEndAction?.takeIf { enabled }?.let { action ->
            CustomAccessibilityAction(action.contentDescription) {
                currentOnDismiss(FormaSwipeDirection.StartToEnd)
                true
            }
        },
        endToStartAction?.takeIf { enabled }?.let { action ->
            CustomAccessibilityAction(action.contentDescription) {
                currentOnDismiss(FormaSwipeDirection.EndToStart)
                true
            }
        }
    )

    SwipeToDismissBox(
        state = state,
        modifier = modifier.semantics { customActions = accessibilityActions },
        enableDismissFromStartToEnd = enabled && startToEndAction != null,
        enableDismissFromEndToStart = enabled && endToStartAction != null,
        backgroundContent = {
            val (action, alignment) = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> startToEndAction to Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> endToStartAction to Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled -> null to Alignment.Center
            }
            if (action != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(action.containerColor),
                    contentAlignment = alignment
                ) {
                    FormaIcon(
                        imageVector = action.icon,
                        contentDescription = action.contentDescription,
                        tint = action.contentColor,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .size(24.dp)
                    )
                }
            }
        },
        content = { content() }
    )
}
