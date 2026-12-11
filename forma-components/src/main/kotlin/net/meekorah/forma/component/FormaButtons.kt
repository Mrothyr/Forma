/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.shape.formaCornerDp

// ---------------------------------------------------------------------------
// FormaActionButton — unified action button with Forma-shaped corners
// ---------------------------------------------------------------------------

/** Visual style of a [FormaActionButton]. */
enum class FormaActionButtonStyle {
    /** Filled primary button — highest emphasis. */
    Filled,
    /** Filled tonal button — medium emphasis. */
    Tonal,
    /** Outlined button — low emphasis. */
    Outlined,
    /** Text-only button — lowest emphasis. */
    Text
}

/**
 * Forma-styled action button that scales corner radius with [LocalCardRoundness]
 * and provides four emphasis levels via [style].
 *
 * Designed for dialog footers, form actions, and inline confirmations.
 *
 * @param onClick Callback when tapped.
 * @param text Button label.
 * @param style Visual emphasis level (default: [FormaActionButtonStyle.Filled]).
 * @param icon Optional leading icon.
 * @param enabled Whether the button is interactive.
 * @param destructive When `true`, tints the button with the error color scheme.
 */
@Composable
fun FormaActionButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    style: FormaActionButtonStyle = FormaActionButtonStyle.Filled,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false
) {
    val roundness = LocalCardRoundness.current
    val shape = RoundedCornerShape(formaCornerDp(16, roundness))

    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }

    when (style) {
        FormaActionButtonStyle.Filled -> {
            val colors = if (destructive) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            } else {
                ButtonDefaults.buttonColors()
            }
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                colors = colors,
                content = content
            )
        }

        FormaActionButtonStyle.Tonal -> {
            val colors = if (destructive) {
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            } else {
                ButtonDefaults.filledTonalButtonColors()
            }
            FilledTonalButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                colors = colors,
                content = content
            )
        }

        FormaActionButtonStyle.Outlined -> {
            val colors = if (destructive) {
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            } else {
                ButtonDefaults.outlinedButtonColors()
            }
            val border = if (destructive) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.outlinedButtonBorder(enabled)
            }
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                colors = colors,
                border = border,
                content = content
            )
        }

        FormaActionButtonStyle.Text -> {
            val colors = if (destructive) {
                ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            } else {
                ButtonDefaults.textButtonColors()
            }
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                colors = colors,
                content = content
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaTonalIconButton — tonal icon button with Forma-shaped corners
// ---------------------------------------------------------------------------

/**
 * Forma-styled [FilledTonalIconButton] with corner radius scaled by
 * [LocalCardRoundness]. Suitable for toolbar actions, inline icon triggers,
 * and secondary action buttons.
 *
 * @param onClick Callback when tapped.
 * @param icon The icon to display.
 * @param contentDescription Accessibility description.
 * @param containerColor Override for the tonal container color.
 * @param contentColor Override for the icon tint color.
 * @param enabled Whether the button is interactive.
 */
@Composable
fun FormaTonalIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    enabled: Boolean = true
) {
    val roundness = LocalCardRoundness.current
    val shape = RoundedCornerShape(formaCornerDp(14, roundness))

    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}
