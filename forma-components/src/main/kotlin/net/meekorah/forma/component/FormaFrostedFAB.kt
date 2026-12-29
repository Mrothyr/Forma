/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.LocalContentColor
import net.meekorah.forma.FormaDesign
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp

private val FabDefaultSize = 56.dp
private const val TranslucentContainerAlpha = 0.85f

/**
 * FAB with an optional translucent ("frosted") look.
 *
 * With [blurEnabled] the container is drawn at 85 % opacity with a fixed shadow instead of the
 * standard Material FAB. This is **not** a backdrop blur: Compose cannot blur the content behind
 * a composable without an explicitly captured layer. [elevation] and [fabElevation] only apply when
 * [blurEnabled] is `false`.
 *
 * @param elevation Material elevation; prefer [fabElevation], which takes precedence.
 * @param fabElevation Forma elevation of the standard (non-translucent) FAB.
 */
@Composable
fun FormaFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = FormaDesign.colorScheme.primaryContainer,
    contentColor: Color = FormaDesign.colorScheme.onPrimaryContainer,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(
        defaultElevation = 4.dp,
        pressedElevation = 6.dp
    ),
    blurEnabled: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
    fabElevation: FormaFabElevation? = null,
    content: @Composable () -> Unit
) {
    if (blurEnabled) {
        val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }

        Box(
            modifier = modifier
                .shadow(elevation = 6.dp, shape = shape, clip = false)
                .defaultMinSize(minWidth = FabDefaultSize, minHeight = FabDefaultSize),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(containerColor.copy(alpha = TranslucentContainerAlpha))
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .clickable(
                        interactionSource = resolvedInteractionSource,
                        indication = ripple(),
                        onClick = onClick
                    )
                    .semantics { role = Role.Button },
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    content()
                }
            }
        }
    } else {
        FloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = fabElevation?.let {
                FloatingActionButtonDefaults.elevation(defaultElevation = it.default, pressedElevation = it.pressed)
            } ?: elevation,
            interactionSource = interactionSource ?: remember { MutableInteractionSource() },
            content = content
        )
    }
}

/**
 * Elevation of a [FormaFloatingActionButton].
 *
 * @property default Elevation at rest.
 * @property pressed Elevation while pressed.
 */
data class FormaFabElevation(
    val default: Dp = 4.dp,
    val pressed: Dp = 6.dp
)
