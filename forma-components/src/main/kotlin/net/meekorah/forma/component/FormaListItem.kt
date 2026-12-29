/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaOverlayMode
import net.meekorah.forma.components.R
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.LocalFormaFrameStyle
import net.meekorah.forma.LocalFormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaSpacing

// ---------------------------------------------------------------------------
// FormaListItemDefaults
// ---------------------------------------------------------------------------

/**
 * Default dimension and typography constants for Forma list item components.
 *
 * The padding, spacing, avatar and height constants describe the `Standard` density and the fixed `compact` variant;
 * regular items take their values from [net.meekorah.forma.FormaSpacing] and follow the density setting.
 */
object FormaListItemDefaults {
    /** Minimum height of a list item. */
    val MinHeight: Dp = 56.dp
    /** Alpha of headline and supporting text when the item is disabled (Material disabled-content alpha). */
    const val DisabledTextAlpha: Float = 0.38f
    /** Size of the leading avatar or check tile. */
    val AvatarSize: Dp = 48.dp
    /** Avatar size in compact items. */
    val CompactAvatarSize: Dp = 44.dp
    /** Horizontal content padding. */
    val HorizontalPadding: Dp = 16.dp
    /** Horizontal content padding in compact items. */
    val CompactHorizontalPadding: Dp = 14.dp
    /** Vertical content padding. */
    val VerticalPadding: Dp = 12.dp
    /** Vertical content padding in compact items. */
    val CompactVerticalPadding: Dp = 10.dp
    /** Gap between leading element and text. */
    val Spacing: Dp = 16.dp
    /** Gap between leading element and text in compact items. */
    val CompactSpacing: Dp = 14.dp
    /** Gap between text and trailing content. */
    val TrailingSpacing: Dp = 12.dp
    /** Size of the trailing icon. */
    val TrailingIconSize: Dp = 22.dp

    /** Default text style of the headline. */
    @Composable
    fun headlineStyle(): TextStyle = FormaDesign.typography.titleMedium

    /** Default text style of the supporting text. */
    @Composable
    fun supportingStyle(): TextStyle = FormaDesign.typography.bodyMedium

    /** Default text style of the secondary supporting line. */
    @Composable
    fun metaStyle(): TextStyle = FormaDesign.typography.labelMedium

    /** Default shape of a list item. */
    @Composable
    fun shape(): Shape = FormaDesign.shapes.extraLarge
}

// ---------------------------------------------------------------------------
// FormaIconTileSize & FormaLeadingIconTile
// ---------------------------------------------------------------------------

/**
 * Size presets for leading icon tiles.
 * @property Medium 44 dp tile.
 * @property Large 64 dp tile.
 */
enum class FormaIconTileSize { Medium, Large }

/** Rounded icon tile used as the leading element in list items and settings rows. */
@Composable
fun FormaLeadingIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: FormaIconTileSize = FormaIconTileSize.Medium,
    selected: Boolean = false,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    contentDescription: String? = null
) {
    val tileSize = if (size == FormaIconTileSize.Large) 64.dp else 44.dp
    val iconSize = if (size == FormaIconTileSize.Large) 32.dp else 20.dp
    val shape = if (size == FormaIconTileSize.Large) {
        FormaDesign.shapes.largeIncreased
    } else {
        FormaDesign.shapes.medium
    }
    val resolvedContainer = when {
        containerColor.isSpecified -> containerColor
        selected -> FormaDesign.colorScheme.primary
        else -> FormaDesign.colorScheme.secondaryContainer
    }
    val resolvedContent = when {
        contentColor.isSpecified -> contentColor
        selected -> FormaDesign.colorScheme.onPrimary
        else -> FormaDesign.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier.size(tileSize),
        shape = shape,
        color = resolvedContainer,
        contentColor = resolvedContent,
        shadowElevation = FormaElevation.Flat
    ) {
        Box(contentAlignment = Alignment.Center) {
            FormaIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaListItem (without highlight pulse logic)
// ---------------------------------------------------------------------------

/**
 * Primary list-item composable with headline, supporting text, avatar, trailing action,
 * and swipe-to-action support. Adapts spacing and shape to [FormaDensity] and [FormaFrameStyle].
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FormaListItem(
    headline: String,
    supporting: String? = null,
    supporting2: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    avatarName: String? = null,
    photoUri: String? = null,
    avatarShape: Shape? = null,
    badgeIcon: ImageVector? = null,
    badgeColor: Color? = null,
    headlineColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectable: Boolean = false,
    toggled: Boolean? = null,
    role: Role? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    containerColor: Color = Color.Unspecified,
    headlineStyle: TextStyle = FormaListItemDefaults.headlineStyle(),
    headlineMaxLines: Int = 3,
    supportingMaxLines: Int = Int.MAX_VALUE,
    selectedItemDescription: String = stringResource(R.string.forma_selected),
    leadingContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable ColumnScope.() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    // Regular items follow the density setting; compact items keep their fixed tight values.
    val verticalPadding = if (isCompact) {
        FormaListItemDefaults.CompactVerticalPadding
    } else {
        FormaSpacing.itemVerticalPadding()
    }
    val horizontalPadding = if (isCompact) {
        FormaListItemDefaults.CompactHorizontalPadding
    } else {
        FormaSpacing.horizontalPadding()
    }
    val avatarSize = if (isCompact) {
        FormaListItemDefaults.CompactAvatarSize
    } else {
        FormaSpacing.itemAvatarSize()
    }
    val spacing = if (isCompact) {
        FormaListItemDefaults.CompactSpacing
    } else {
        FormaSpacing.itemSpacing()
    }
    val minHeight = if (isCompact) FormaListItemDefaults.MinHeight else FormaSpacing.itemMinHeight()

    val frameStyle = LocalFormaFrameStyle.current
    val elevationStyle = LocalFormaElevationStyle.current
    val insideFrame = LocalInsideFormaFrame.current

    val baseContainer = when {
        containerColor.isSpecified -> containerColor
        selected -> FormaDesign.colorScheme.secondaryContainer
        !insideFrame && frameStyle == FormaFrameStyle.Card ->
            FormaDesign.colorScheme.surfaceContainerLow
        else -> Color.Transparent
    }
    val effectiveContainer = if (selectable || selected) {
        val animatedBaseContainer by animateColorAsState(
            targetValue = baseContainer,
            animationSpec = FormaMotion.colorChange(),
            label = "FormaListItemContainer"
        )
        animatedBaseContainer
    } else {
        baseContainer
    }

    val isSelected = selected
    val toggleState = toggled
    val resolvedRole = role ?: if (selectable) Role.Checkbox else Role.Button

    val roundness = LocalCardRoundness.current
    val restCorner = formaCornerDp(20, roundness)
    val itemShape = remember(restCorner) { RoundedCornerShape(restCorner) }

    val hasClickAction = (onClick != null || onLongClick != null) && enabled
    val clickModifier = if (hasClickAction) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val itemScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = FormaMotion.pressFeedback(),
            label = "FormaListItemScale"
        )
        Modifier
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = true,
                onClickLabel = onClickLabel,
                role = resolvedRole,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick,
                onClick = onClick ?: {}
            )
    } else Modifier

    val surfaceElevation = if (!insideFrame && frameStyle == FormaFrameStyle.Card) {
        formaElevationDp(elevationStyle)
    } else {
        FormaElevation.Flat
    }
    val surfaceBorder = if (!insideFrame && frameStyle == FormaFrameStyle.Outlined) {
        BorderStroke(1.dp, FormaDesign.colorScheme.outlineVariant)
    } else {
        null
    }

    Surface(
        color = effectiveContainer,
        contentColor = when {
            selected -> FormaDesign.colorScheme.onSecondaryContainer
            // Overlay content color is set by the overlay; elsewhere an ancestor Surface may be missing,
            // and the Material default (black) would be unreadable on dark containers.
            LocalFormaOverlayMode.current -> LocalContentColor.current
            else -> FormaDesign.colorScheme.onSurface
        },
        shape = itemShape,
        shadowElevation = surfaceElevation,
        border = surfaceBorder,
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .semantics(mergeDescendants = true) {
                if (selectable || isSelected) {
                    this.selected = isSelected
                }
                if (!enabled) {
                    disabled()
                }
                if (hasClickAction) {
                    this.role = resolvedRole
                }
                if (toggleState != null) {
                    this.toggleableState = ToggleableState(toggleState)
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(spacing))
            } else if (selected) {
                val checkShape = avatarShape ?: formaAvatarStyle().shape
                Surface(
                    modifier = Modifier.size(avatarSize),
                    shape = checkShape,
                    color = FormaDesign.colorScheme.primary,
                    shadowElevation = FormaElevation.Flat
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = selectedItemDescription,
                            tint = FormaDesign.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(spacing))
            } else if (avatarName != null) {
                FormaAvatar(
                    name = avatarName,
                    photoUri = photoUri,
                    icon = leadingIcon,
                    shape = avatarShape,
                    badgeIcon = badgeIcon,
                    badgeColor = badgeColor,
                    modifier = Modifier.size(avatarSize)
                )
                Spacer(modifier = Modifier.width(spacing))
            } else if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(spacing))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (enabled) 1f else FormaListItemDefaults.DisabledTextAlpha)
            ) {
                FormaText(
                    text = headline,
                    style = headlineStyle,
                    color = headlineColor,
                    maxLines = headlineMaxLines,
                    overflow = TextOverflow.Ellipsis
                )
                if (!supporting.isNullOrBlank()) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant,
                        maxLines = supportingMaxLines,
                        overflow = if (supportingMaxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis
                    )
                }
                if (!supporting2.isNullOrBlank()) {
                    FormaText(
                        text = supporting2,
                        style = FormaListItemDefaults.metaStyle(),
                        color = FormaDesign.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                supportingContent?.invoke(this)
            }

            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(FormaListItemDefaults.TrailingSpacing))
                FormaIcon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = FormaDesign.colorScheme.primary,
                    modifier = Modifier.size(FormaListItemDefaults.TrailingIconSize)
                )
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(FormaListItemDefaults.TrailingSpacing))
                trailingContent()
            }
        }
    }
}
