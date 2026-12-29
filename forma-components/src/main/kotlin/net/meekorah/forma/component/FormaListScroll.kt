/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Vertical A–Z sidebar for fast-scrolling through an alphabetically sorted list. */
@Composable
fun FormaAlphabetSideBar(
    alphabet: List<Char>,
    selectedChar: Char?,
    modifier: Modifier = Modifier,
    onLetterSelected: (Char) -> Unit,
    onDragEnd: () -> Unit
) {
    var columnHeight by remember { mutableStateOf(0) }
    val currentOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    fun letterAt(y: Float): Char? {
        if (columnHeight <= 0 || alphabet.isEmpty()) return null
        val index = (y / (columnHeight.toFloat() / alphabet.size)).toInt()
        return alphabet.getOrNull(index.coerceIn(0, alphabet.lastIndex))
    }

    // The visual bar stays 24 dp wide; the touch area is widened to the 48 dp minimum.
    Box(
        modifier = modifier
            .width(FormaMinTouchTarget)
            .wrapContentHeight()
            .onGloballyPositioned { columnHeight = it.size.height }
            .pointerInput(alphabet) {
                detectTapGestures(
                    onPress = { offset ->
                        letterAt(offset.y)?.let { currentOnLetterSelected(it) }
                        tryAwaitRelease()
                        currentOnDragEnd()
                    }
                )
            }
            .pointerInput(alphabet) {
                detectVerticalDragGestures(
                    onDragStart = { offset -> letterAt(offset.y)?.let { currentOnLetterSelected(it) } },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragEnd() }
                ) { change, _ ->
                    letterAt(change.position.y)?.let { currentOnLetterSelected(it) }
                }
            },
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            modifier = Modifier.width(24.dp),
            color = Color.Transparent,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                alphabet.forEach { char ->
                    val isSelected = char == selectedChar

                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            // Exposes each letter to TalkBack, which cannot use the drag gesture.
                            .semantics {
                                contentDescription = char.toString()
                                role = Role.Button
                                onClick {
                                    currentOnLetterSelected(char)
                                    currentOnDragEnd()
                                    true
                                }
                            }
                            .background(if (isSelected) FormaDesign.colorScheme.primary else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaText(
                            text = char.toString(),
                            style = FormaDesign.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) FormaDesign.colorScheme.onPrimary
                            else FormaDesign.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}
