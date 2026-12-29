/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.FormaSpacing
import androidx.compose.foundation.layout.heightIn

// ---------------------------------------------------------------------------
// FormaResetButton
// ---------------------------------------------------------------------------

/** "Reset to default" button with an undo icon and color-change animation. */
@Composable
fun FormaResetButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Restore,
    enabled: Boolean = true
) {
    val roundness = LocalCardRoundness.current
    val shape = RoundedCornerShape(formaCornerDp(16, roundness))

    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = shape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = FormaDesign.colorScheme.surfaceContainerHighest,
            contentColor = FormaDesign.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        FormaIcon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = FormaDesign.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(10.dp))
        FormaText(
            text = text,
            style = FormaDesign.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ---------------------------------------------------------------------------
// FormaExpressiveButton
// ---------------------------------------------------------------------------

/** Fully themed button with shape morphing on press, supporting filled/tonal/outlined variants. */
@Composable
fun FormaExpressiveButton(
    onClick: () -> Unit,
    icon: ImageVector? = null,
    painter: Painter? = null,
    label: String? = null,
    containerColor: Color = FormaDesign.colorScheme.primaryContainer,
    contentColor: Color = FormaDesign.colorScheme.onPrimaryContainer,
    size: Dp = FormaSpacing.iconTileButtonSize(),
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    labelMaxLines: Int = 1
) {
    if (label == null) FormaWarnMissingDescription("FormaExpressiveButton", contentDescription)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val roundness = LocalCardRoundness.current

    val restCorner = formaCornerDp((size.value * 0.45f).roundToInt(), roundness)
    val pressedCorner = formaCornerDp((size.value * 0.26f).roundToInt(), roundness)
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) pressedCorner else restCorner,
        animationSpec = FormaMotion.pressFeedback(),
        label = "FormaExpressiveButtonCorner"
    )

    val description = contentDescription
    val hasVisibleLabel = label != null

    val effectiveContainerColor = if (enabled) {
        containerColor
    } else {
        containerColor.copy(alpha = 0.38f)
    }
    val effectiveContentColor = if (enabled) {
        contentColor
    } else {
        contentColor.copy(alpha = 0.38f)
    }
    val effectiveLabelColor = if (enabled) {
        FormaDesign.colorScheme.onSurface
    } else {
        FormaDesign.colorScheme.onSurface.copy(alpha = 0.38f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics(mergeDescendants = true) {
            if (!hasVisibleLabel && description != null) {
                this.contentDescription = description
            }
        }
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .height(size.coerceAtLeast(FormaMinTouchTarget))
                .widthIn(max = size * 1.3f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(cornerRadius),
            color = effectiveContainerColor,
            contentColor = effectiveContentColor,
            interactionSource = interactionSource,
            shadowElevation = FormaElevation.Flat
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (icon != null) {
                    FormaIcon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(iconSize),
                        tint = effectiveContentColor
                    )
                } else if (painter != null) {
                    FormaIcon(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier.size(iconSize),
                        tint = if (enabled) Color.Unspecified else effectiveContentColor
                    )
                }
            }
        }
        if (label != null) {
            Spacer(modifier = Modifier.height(8.dp))
            FormaText(
                text = label,
                style = FormaDesign.typography.labelMediumEmphasized,
                color = effectiveLabelColor,
                textAlign = TextAlign.Center,
                maxLines = labelMaxLines,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
