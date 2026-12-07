/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import net.meekorah.forma.LocalCardRoundness
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** Describes one side of a swipe-to-action gesture (icon, colors, enabled state). */
data class FormaSwipeAction(
    val icon: ImageVector,
    val contentDescription: String,
    val containerColor: Color,
    val contentColor: Color,
    val enabled: Boolean = true
)

/**
 * Container that enables horizontal swipe-to-action gestures on its [content].
 *
 * Supports independent left and right actions with haptic feedback, threshold-based
 * arming, and spring-animated snap-back.
 */
@Composable
fun FormaSwipeToActionBox(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    swipeRightAction: FormaSwipeAction? = null,
    swipeLeftAction: FormaSwipeAction? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onSwipeRight: () -> Unit = {},
    onSwipeLeft: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val hasRight = swipeRightAction != null && swipeRightAction.enabled
    val hasLeft = swipeLeftAction != null && swipeLeftAction.enabled

    if (!enabled || (!hasRight && !hasLeft)) {
        Box(modifier = modifier) {
            content()
        }
        return
    }

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val cardRoundness = LocalCardRoundness.current

    val thresholdPx = with(density) { 54.dp.toPx() }
    val maxDragPx = with(density) { 110.dp.toPx() }
    val initialDeadzonePx = with(density) { 4.dp.toPx() }

    var offsetX by remember { mutableFloatStateOf(0f) }
    var hasTriggeredHaptic by remember { mutableStateOf(false) }

    val outerShape = RoundedCornerShape(cardRoundness.dp)
    val slidingShape = RoundedCornerShape(16.dp)

    val isSwipingRight by remember {
        derivedStateOf { offsetX > 0.5f && hasRight }
    }
    val isSwipingLeft by remember {
        derivedStateOf { offsetX < -0.5f && hasLeft }
    }
    val isDragging by remember {
        derivedStateOf { abs(offsetX) > 1f }
    }
    val isArmed by remember {
        derivedStateOf { abs(offsetX) >= thresholdPx }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
    ) {
        if (isSwipingRight && swipeRightAction != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(swipeRightAction.containerColor),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 24.dp)
                        .graphicsLayer {
                            val current = abs(offsetX)
                            val progress = (current / thresholdPx).coerceIn(0f, 1f)
                            val armed = current >= thresholdPx
                            val scale = if (armed) 1.12f else (0.8f + (progress * 0.2f))
                            scaleX = scale
                            scaleY = scale
                            alpha = if (armed) 1f else 0.70f + (progress * 0.30f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val armed = isArmed
                    Surface(
                        shape = CircleShape,
                        color = swipeRightAction.contentColor.copy(alpha = if (armed) 0.30f else 0.18f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = swipeRightAction.icon,
                                contentDescription = swipeRightAction.contentDescription,
                                tint = swipeRightAction.contentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        } else if (isSwipingLeft && swipeLeftAction != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(swipeLeftAction.containerColor),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 24.dp)
                        .graphicsLayer {
                            val current = abs(offsetX)
                            val progress = (current / thresholdPx).coerceIn(0f, 1f)
                            val armed = current >= thresholdPx
                            val scale = if (armed) 1.12f else (0.8f + (progress * 0.2f))
                            scaleX = scale
                            scaleY = scale
                            alpha = if (armed) 1f else 0.70f + (progress * 0.30f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val armed = isArmed
                    Surface(
                        shape = CircleShape,
                        color = swipeLeftAction.contentColor.copy(alpha = if (armed) 0.30f else 0.18f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = swipeLeftAction.icon,
                                contentDescription = swipeLeftAction.contentDescription,
                                tint = swipeLeftAction.contentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .then(
                    if (isDragging) {
                        Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = slidingShape,
                                clip = false
                            )
                            .clip(slidingShape)
                    } else {
                        Modifier
                    }
                )
                .background(
                    color = containerColor,
                    shape = if (isDragging) slidingShape else RoundedCornerShape(0.dp)
                )
                .pointerInput(enabled, hasRight, hasLeft) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            hasTriggeredHaptic = false
                        },
                        onDragEnd = {
                            val finalOffset = offsetX
                            if (finalOffset >= thresholdPx && hasRight) {
                                onSwipeRight()
                            } else if (finalOffset <= -thresholdPx && hasLeft) {
                                onSwipeLeft()
                            }
                            hasTriggeredHaptic = false
                            scope.launch {
                                Animatable(finalOffset).animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        stiffness = Spring.StiffnessMedium,
                                        dampingRatio = Spring.DampingRatioLowBouncy
                                    )
                                ) {
                                    offsetX = value
                                }
                            }
                        },
                        onDragCancel = {
                            hasTriggeredHaptic = false
                            val current = offsetX
                            scope.launch {
                                Animatable(current).animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        stiffness = Spring.StiffnessMedium,
                                        dampingRatio = Spring.DampingRatioLowBouncy
                                    )
                                ) {
                                    offsetX = value
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()

                            val currentMag = abs(offsetX)
                            val friction = if (currentMag < initialDeadzonePx) 0.90f else 1.0f
                            val rawNext = offsetX + (dragAmount * friction)

                            val next = when {
                                rawNext > 0 && !hasRight -> 0f
                                rawNext < 0 && !hasLeft -> 0f
                                else -> rawNext
                            }

                            val direction = if (next >= 0) 1f else -1f
                            val mag = abs(next)
                            val dampedMag = if (mag > thresholdPx) {
                                thresholdPx + ((mag - thresholdPx) * 0.28f)
                            } else {
                                mag
                            }
                            val clamped = (dampedMag * direction).coerceIn(-maxDragPx, maxDragPx)
                            offsetX = clamped

                            if (abs(clamped) >= thresholdPx && !hasTriggeredHaptic) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                hasTriggeredHaptic = true
                            } else if (abs(clamped) < thresholdPx && hasTriggeredHaptic) {
                                hasTriggeredHaptic = false
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}
