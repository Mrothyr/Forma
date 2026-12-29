/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.motion.FormaMotion
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.components.R

private val ScrollToTopSize = 56.dp

/** Extra bottom padding applied to the scroll-to-top button to clear the floating nav bar. */
val LocalScrollToTopBottomPadding: ProvidableCompositionLocal<Dp> = compositionLocalOf { 0.dp }

/** Callback to show the floating nav bar when the user taps scroll-to-top. */
val LocalShowFloatingNavBar: ProvidableCompositionLocal<(() -> Unit)?> = compositionLocalOf { null }

/** Animated FAB-style button that appears when the user has scrolled away from the top. */
@Composable
fun FormaScrollToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp? = null,
    contentDescription: String = stringResource(R.string.forma_scroll_to_top)
) {
    val extraPadding = bottomPadding ?: LocalScrollToTopBottomPadding.current
    val showNavBar = LocalShowFloatingNavBar.current

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                animationSpec = FormaMotion.spatialDefault(),
                initialScale = 0.7f
            ) + fadeIn(animationSpec = FormaMotion.effectsDefault()),
            exit = scaleOut(
                animationSpec = FormaMotion.spatialFast(),
                targetScale = 0.7f
            ) + fadeOut(animationSpec = FormaMotion.effectsFast()),
            modifier = modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp + extraPadding)
        ) {
            FilledTonalIconButton(
                onClick = {
                    showNavBar?.invoke()
                    onClick()
                },
                shapes = IconButtonDefaults.shapes(
                    shape = FormaDesign.shapes.extraLarge,
                    pressedShape = FormaDesign.shapes.medium
                ),
                modifier = Modifier.size(ScrollToTopSize),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = FormaDesign.colorScheme.secondaryContainer,
                    contentColor = FormaDesign.colorScheme.onSecondaryContainer
                )
            ) {
                FormaIcon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = contentDescription
                )
            }
        }
    }
}
