/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress

private const val MinVisibleAmplitudePx = 0.05f
private const val PhaseDurationMs = 1400

/**
 * Custom slider with an animated sine-wave on the active track when [isPlaying] is true.
 *
 * The wave animates continuously with adjustable amplitude and phase, tapering at both
 * ends for a polished look. Used as the media playback scrub bar.
 */
@Composable
fun FormaWavySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    activeColor: Color = FormaDesign.colorScheme.primary,
    inactiveColor: Color = FormaDesign.colorScheme.outlineVariant.copy(alpha = 0.35f),
    handleColor: Color = FormaDesign.colorScheme.primary,
    sliderHeight: Dp = 24.dp
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    val density = LocalDensity.current
    val baseAmplitudePx = with(density) { 3.2.dp.toPx() }

    val animatedAmplitude by animateFloatAsState(
        targetValue = if (isPlaying) baseAmplitudePx else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "WavyAmplitudeAnimation"
    )

    // The phase only runs while a wave is visible; an idle slider must not keep redrawing every frame.
    val phase = remember { Animatable(0f) }
    val isWaving = isPlaying || animatedAmplitude > MinVisibleAmplitudePx
    LaunchedEffect(isWaving) {
        while (isWaving) {
            phase.animateTo(
                targetValue = (2 * PI).toFloat(),
                animationSpec = tween(durationMillis = PhaseDurationMs, easing = LinearEasing)
            )
            phase.snapTo(0f)
        }
    }

    // Reused across frames: a Path is a native object and must not be allocated per draw.
    val wavePath = remember { Path() }
    val wavelengthPx = with(density) { 20.dp.toPx() }
    val strokeWidthPx = with(density) { 3.5.dp.toPx() }
    val handleHeightPx = with(density) { 14.dp.toPx() }
    val handleWidthPx = with(density) { 4.dp.toPx() }

    Box(
        modifier = modifier
            .height(sliderHeight)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(0f, 1f), 0f..1f)
                setProgress { target ->
                    currentOnValueChange(target.coerceIn(0f, 1f))
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    currentOnValueChange(fraction)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        currentOnValueChange(fraction)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val centerY = size.height / 2f
            val currentX = (value.coerceIn(0f, 1f) * width)

            if (currentX < width) {
                drawLine(
                    color = inactiveColor,
                    start = Offset(currentX, centerY),
                    end = Offset(width, centerY),
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round
                )
            }

            if (currentX > 0f) {
                if (animatedAmplitude > MinVisibleAmplitudePx) {
                    val path = wavePath
                    path.rewind()
                    path.moveTo(0f, centerY)

                    val taperLength = (wavelengthPx * 0.75f).coerceAtMost(currentX * 0.5f)
                    val stepPx = with(density) { 1.5.dp.toPx() }

                    var x = 0f
                    while (x < currentX) {
                        val startDist = x
                        val endDist = currentX - x
                        val minEdgeDist = minOf(startDist, endDist)
                        val taperFactor = if (taperLength > 0f) {
                            (minEdgeDist / taperLength).coerceIn(0f, 1f)
                        } else 1f
                        val smoothTaper = taperFactor * taperFactor * (3f - 2f * taperFactor)

                        val waveY =
                            centerY + animatedAmplitude * smoothTaper * sin((x / wavelengthPx) * 2 * PI - phase.value).toFloat()
                        path.lineTo(x, waveY)
                        x += stepPx
                    }
                    path.lineTo(currentX, centerY)

                    drawPath(
                        path = path,
                        color = activeColor,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    )
                } else {
                    drawLine(
                        color = activeColor,
                        start = Offset(0f, centerY),
                        end = Offset(currentX, centerY),
                        strokeWidth = strokeWidthPx,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Keep the handle fully inside the canvas at both ends instead of clipping its outer half.
            val handleCenterX = currentX.coerceIn(handleWidthPx / 2f, (width - handleWidthPx / 2f).coerceAtLeast(handleWidthPx / 2f))
            drawRoundRect(
                color = handleColor,
                topLeft = Offset(handleCenterX - handleWidthPx / 2f, centerY - handleHeightPx / 2f),
                size = Size(handleWidthPx, handleHeightPx),
                cornerRadius = CornerRadius(handleWidthPx / 2f, handleWidthPx / 2f)
            )
        }
    }
}
