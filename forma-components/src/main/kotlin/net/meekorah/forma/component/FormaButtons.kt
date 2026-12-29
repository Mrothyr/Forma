/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import net.meekorah.forma.FormaDesign
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaOverlayMode
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.FormaSpacing
import androidx.compose.foundation.layout.heightIn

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
 * @param loading When `true`, replaces icon+label with an inline spinner and disables interaction.
 * @param destructive When `true`, tints the button with the error color scheme.
 * @param contentPadding Override internal content padding.
 */
@Composable
fun FormaActionButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    style: FormaActionButtonStyle = FormaActionButtonStyle.Filled,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    destructive: Boolean = false,
    contentPadding: PaddingValues = FormaSpacing.buttonContentPadding()
) {
    val roundness = LocalCardRoundness.current
    val isOverlay = LocalFormaOverlayMode.current
    val shape = RoundedCornerShape(formaCornerDp(16, roundness))

    val spinnerColor = when (style) {
        FormaActionButtonStyle.Filled -> if (destructive) FormaDesign.colorScheme.onError else FormaDesign.colorScheme.onPrimary
        FormaActionButtonStyle.Tonal -> if (destructive) FormaDesign.colorScheme.onErrorContainer else FormaDesign.colorScheme.onSecondaryContainer
        FormaActionButtonStyle.Outlined -> if (destructive) FormaDesign.colorScheme.error else FormaDesign.colorScheme.primary
        FormaActionButtonStyle.Text -> if (destructive) FormaDesign.colorScheme.error else FormaDesign.colorScheme.primary
    }

    val content: @Composable RowScope.() -> Unit = {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn() togetherWith fadeOut() using SizeTransform(clip = false) },
            label = "FormaActionButtonLoading"
        ) { isLoading ->
            if (isLoading) {
                FormaCircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = spinnerColor
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        FormaIcon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    FormaText(text = text, style = FormaDesign.typography.labelLarge)
                }
            }
        }
    }

    val effectiveEnabled = enabled && !loading
    val buttonModifier = modifier.heightIn(min = FormaSpacing.buttonMinHeight())

    when (style) {
        FormaActionButtonStyle.Filled -> {
            val colors = if (destructive) {
                ButtonDefaults.buttonColors(
                    containerColor = FormaDesign.colorScheme.error,
                    contentColor = FormaDesign.colorScheme.onError
                )
            } else {
                ButtonDefaults.buttonColors()
            }
            Button(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                contentPadding = contentPadding,
                content = content
            )
        }

        FormaActionButtonStyle.Tonal -> {
            val colors = if (destructive) {
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = FormaDesign.colorScheme.errorContainer,
                    contentColor = FormaDesign.colorScheme.onErrorContainer
                )
            } else {
                ButtonDefaults.filledTonalButtonColors()
            }
            FilledTonalButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                contentPadding = contentPadding,
                content = content
            )
        }

        FormaActionButtonStyle.Outlined -> {
            val colors = when {
                destructive -> ButtonDefaults.outlinedButtonColors(
                    contentColor = FormaDesign.colorScheme.error
                )
                isOverlay -> ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
                else -> ButtonDefaults.outlinedButtonColors()
            }
            val border = when {
                destructive -> BorderStroke(1.dp, FormaDesign.colorScheme.error)
                isOverlay -> BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                else -> ButtonDefaults.outlinedButtonBorder(effectiveEnabled)
            }
            OutlinedButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                border = border,
                contentPadding = contentPadding,
                content = content
            )
        }

        FormaActionButtonStyle.Text -> {
            val colors = if (destructive) {
                ButtonDefaults.textButtonColors(
                    contentColor = FormaDesign.colorScheme.error
                )
            } else {
                ButtonDefaults.textButtonColors()
            }
            TextButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                contentPadding = contentPadding,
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
 * In [overlay mode][LocalFormaOverlayMode], defaults to semi-transparent white
 * container with white icon — suitable for controls over dark/image backgrounds.
 *
 * @param onClick Callback when tapped.
 * @param icon The icon to display.
 * @param contentDescription Accessibility description.
 * @param shape Override button shape. Defaults to Forma-scaled rounded corners.
 * @param containerColor Override for the tonal container color.
 *   [Color.Unspecified] uses theme-appropriate defaults (overlay-aware).
 * @param contentColor Override for the icon tint color.
 *   [Color.Unspecified] uses theme-appropriate defaults (overlay-aware).
 * @param iconSize Size of the icon inside the button.
 * @param enabled Whether the button is interactive.
 */
@Composable
fun FormaTonalIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    shape: Shape? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true
) {
    FormaWarnMissingDescription("FormaTonalIconButton", contentDescription)
    val roundness = LocalCardRoundness.current
    val isOverlay = LocalFormaOverlayMode.current
    val resolvedShape = shape ?: RoundedCornerShape(formaCornerDp(14, roundness))
    val resolvedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        isOverlay -> Color.White.copy(alpha = 0.15f)
        else -> FormaDesign.colorScheme.secondaryContainer
    }
    val resolvedContent = when {
        contentColor != Color.Unspecified -> contentColor
        isOverlay -> Color.White
        else -> FormaDesign.colorScheme.onSecondaryContainer
    }

    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = resolvedShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = resolvedContainer,
            contentColor = resolvedContent
        )
    ) {
        FormaIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
    }
}

// ---------------------------------------------------------------------------
// FormaIconButton — plain icon button (transparent background)
// ---------------------------------------------------------------------------

/**
 * Forma-styled plain [IconButton] with no container fill.
 *
 * In [overlay mode][LocalFormaOverlayMode], the icon defaults to white.
 *
 * @param onClick Callback when tapped.
 * @param icon The icon to display.
 * @param contentDescription Accessibility description.
 * @param contentColor Override for the icon tint color.
 *   [Color.Unspecified] uses theme-appropriate defaults (overlay-aware).
 * @param iconSize Size of the icon inside the button.
 * @param enabled Whether the button is interactive.
 */
@Composable
fun FormaIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentColor: Color = Color.Unspecified,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true
) {
    FormaWarnMissingDescription("FormaIconButton", contentDescription)
    val isOverlay = LocalFormaOverlayMode.current
    val resolvedContent = when {
        contentColor != Color.Unspecified -> contentColor
        isOverlay -> Color.White
        else -> FormaDesign.colorScheme.onSurfaceVariant
    }

    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = resolvedContent
        )
    ) {
        FormaIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
    }
}

// ---------------------------------------------------------------------------
// FormaCheckbox — themed checkbox
// ---------------------------------------------------------------------------

/**
 * Forma-styled [Checkbox] using theme-appropriate colors.
 *
 * @param checked Whether the checkbox is checked.
 * @param onCheckedChange Called when the checked state changes, or `null` for read-only.
 * @param enabled Whether the checkbox is interactive.
 * @param colors Material checkbox colors; prefer [colorSet], which takes precedence.
 * @param colorSet Forma checkbox colors; unspecified entries keep the theme defaults.
 */
@Composable
fun FormaCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors = CheckboxDefaults.colors(),
    colorSet: FormaCheckboxColors? = null
) {
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = colorSet?.toMaterial() ?: colors
    )
}

/**
 * Colors of a [FormaCheckbox]. Entries left at [Color.Unspecified] keep the theme default.
 *
 * @property checked Fill of the box while checked.
 * @property unchecked Border of the box while unchecked.
 * @property checkmark Color of the check mark.
 */
data class FormaCheckboxColors(
    val checked: Color = Color.Unspecified,
    val unchecked: Color = Color.Unspecified,
    val checkmark: Color = Color.Unspecified
)

@Composable
private fun FormaCheckboxColors.toMaterial(): CheckboxColors = CheckboxDefaults.colors(
    checkedColor = checked,
    uncheckedColor = unchecked,
    checkmarkColor = checkmark
)
