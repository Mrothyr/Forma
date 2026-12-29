/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import net.meekorah.forma.FormaDesign
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.remember

/** Centered loading indicator occupying the full parent size. */
@Composable
fun FormaFullScreenLoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        FormaLoadingIndicatorView()
    }
}

/** Material 3 Expressive [LoadingIndicator] themed with the primary color. */
@Composable
fun FormaLoadingIndicatorView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        LoadingIndicator(color = FormaDesign.colorScheme.primary)
    }
}

/** [ContainedLoadingIndicator] with Forma surface and primary colors. */
@Composable
fun FormaContainedLoadingIndicatorView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        ContainedLoadingIndicator(
            containerColor = FormaDesign.colorScheme.surfaceContainerHigh,
            indicatorColor = FormaDesign.colorScheme.primary
        )
    }
}

/** Overload of [FormaPullToRefreshIndicator] taking the Forma state instead of the Material one. */
@Composable
fun FormaPullToRefreshIndicator(
    state: FormaPullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    FormaPullToRefreshIndicator(state = state.state, isRefreshing = isRefreshing, modifier = modifier)
}

/** Pull-to-refresh loading indicator positioned at the top of a scrollable container. */
@Composable
fun FormaPullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        PullToRefreshDefaults.LoadingIndicator(
            state = state,
            isRefreshing = isRefreshing,
            containerColor = FormaDesign.colorScheme.surfaceContainerHigh,
            color = FormaDesign.colorScheme.primary
        )
    }
}

/** Indeterminate wavy linear progress bar spanning the full width. */
@Composable
fun FormaLinearProgressIndicator(modifier: Modifier = Modifier) {
    LinearWavyProgressIndicator(
        modifier = modifier.fillMaxWidth(),
        color = FormaDesign.colorScheme.primary,
        trackColor = FormaDesign.colorScheme.surfaceContainerHighest
    )
}

/** Determinate wavy linear progress bar driven by [progress] (0–1). */
@Composable
fun FormaLinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier
) {
    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier.fillMaxWidth(),
        color = FormaDesign.colorScheme.primary,
        trackColor = FormaDesign.colorScheme.surfaceContainerHighest
    )
}

/** Defaults of the progress indicators. */
object FormaProgressDefaults {
    /** Stroke width of the circular progress indicators. */
    val StrokeWidth: Dp = 4.dp
}

/**
 * Indeterminate circular spinner.
 *
 * @param modifier Modifier applied to the indicator; set a size to scale it.
 * @param color Color of the arc; the primary color by default.
 * @param strokeWidth Width of the arc.
 */
@Composable
fun FormaCircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = FormaDesign.colorScheme.primary,
    strokeWidth: Dp = FormaProgressDefaults.StrokeWidth
) {
    CircularProgressIndicator(modifier = modifier, color = color, strokeWidth = strokeWidth)
}

/**
 * Determinate circular progress indicator.
 *
 * @param progress Progress in 0..1, read lazily so that updates only redraw.
 * @param modifier Modifier applied to the indicator; set a size to scale it.
 * @param color Color of the arc; the primary color by default.
 * @param strokeWidth Width of the arc.
 */
@Composable
fun FormaCircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = FormaDesign.colorScheme.primary,
    strokeWidth: Dp = FormaProgressDefaults.StrokeWidth
) {
    CircularProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth,
        trackColor = FormaDesign.colorScheme.surfaceContainerHighest
    )
}

/**
 * State of a [FormaPullToRefreshBox]. Hides the Material pull-to-refresh state from the public API;
 * create it with [rememberFormaPullToRefreshState].
 */
class FormaPullToRefreshState internal constructor(internal val state: PullToRefreshState)

/** Remembers a [FormaPullToRefreshState]. */
@Composable
fun rememberFormaPullToRefreshState(): FormaPullToRefreshState {
    val state = rememberPullToRefreshState()
    return remember(state) { FormaPullToRefreshState(state) }
}

/**
 * Container that adds pull-to-refresh to scrollable [content] and shows the Forma loading indicator.
 *
 * @param isRefreshing Whether a refresh is currently running.
 * @param onRefresh Called when the user pulled far enough; set [isRefreshing] to `true` in response.
 * @param modifier Modifier applied to the container.
 * @param state State of the gesture, e.g. to coordinate several containers.
 * @param contentAlignment Alignment of [content] inside the container.
 * @param content The scrollable content.
 */
@Composable
fun FormaPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: FormaPullToRefreshState = rememberFormaPullToRefreshState(),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state.state,
        contentAlignment = contentAlignment,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = state.state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = FormaDesign.colorScheme.surfaceContainerHigh,
                color = FormaDesign.colorScheme.primary
            )
        },
        content = content
    )
}
