/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaSurfaceStyle
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaOverlayMode
import net.meekorah.forma.LocalFormaSurfaceStyle
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.FormaMaterialShapes
import net.meekorah.forma.shape.FormaShapeDefaults
import net.meekorah.forma.shape.formaAvatarShape
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.shape.rememberFormaMorphShape
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.components.R

/** Remembered accessor for [formaSurfaceStyle]. Convenience wrapper. */
@Composable
fun rememberFormaSurfaceStyle(): FormaSurfaceStyle {
    return formaSurfaceStyle()
}

/**
 * Derives a [FormaSurfaceStyle] from [LocalFormaFrameStyle].
 * Provides backward compatibility for code still reading `showCards`/`showDividers`.
 */
@Composable
fun formaSurfaceStyle(): FormaSurfaceStyle {
    val provided = LocalFormaSurfaceStyle.current
    if (provided != null) return provided
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    return FormaSurfaceStyle(
        showCards = frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
            frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined,
        showDividers = frameStyle == net.meekorah.forma.FormaFrameStyle.Divider
    )
}

// ---------------------------------------------------------------------------
// FormaListItemDefaults
// ---------------------------------------------------------------------------

/** Default dimension and typography constants for Forma list item components. */
object FormaListItemDefaults {
    val MinHeight: Dp = 56.dp
    val AvatarSize: Dp = 48.dp
    val CompactAvatarSize: Dp = 44.dp
    val HorizontalPadding: Dp = 16.dp
    val CompactHorizontalPadding: Dp = 14.dp
    val VerticalPadding: Dp = 12.dp
    val CompactVerticalPadding: Dp = 10.dp
    val Spacing: Dp = 16.dp
    val CompactSpacing: Dp = 14.dp
    val TrailingSpacing: Dp = 12.dp
    val TrailingIconSize: Dp = 22.dp

    @Composable
    fun headlineStyle(): TextStyle = FormaDesign.typography.titleMedium

    @Composable
    fun supportingStyle(): TextStyle = FormaDesign.typography.bodyMedium

    @Composable
    fun metaStyle(): TextStyle = FormaDesign.typography.labelMedium

    @Composable
    fun shape(): Shape = FormaDesign.shapes.extraLarge
}

// ---------------------------------------------------------------------------
// formaGroupedItemShape
// ---------------------------------------------------------------------------

/**
 * Returns a [RoundedCornerShape] with outer corners on first/last items
 * and inner corners between.
 */
fun formaGroupedItemShape(
    index: Int,
    total: Int,
    cornerRadius: Dp = 20.dp,
    innerCorner: Dp = 4.dp
): Shape {
    return when {
        total <= 1 -> RoundedCornerShape(cornerRadius)
        index == 0 -> RoundedCornerShape(
            topStart = cornerRadius, topEnd = cornerRadius,
            bottomStart = innerCorner, bottomEnd = innerCorner
        )
        index == total - 1 -> RoundedCornerShape(
            topStart = innerCorner, topEnd = innerCorner,
            bottomStart = cornerRadius, bottomEnd = cornerRadius
        )
        else -> RoundedCornerShape(innerCorner)
    }
}

/** Composable overload that reads [LocalCardRoundness] and scales corners accordingly. */
@Composable
fun formaGroupedItemShape(
    index: Int,
    total: Int,
    roundness: Int = LocalCardRoundness.current,
    baseCorner: Int = 20,
    innerCorner: Int = 4
): Shape {
    val outerDp = formaCornerDp(baseCorner, roundness)
    val innerDp = formaCornerDp(innerCorner, roundness)
    return formaGroupedItemShape(index, total, outerDp, innerDp)
}

// ---------------------------------------------------------------------------
// FormaGroupedCardContainer
// ---------------------------------------------------------------------------

/** Clipped, colored container for one item in a grouped card stack. */
@Composable
fun FormaGroupedCardContainer(
    index: Int,
    total: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    cornerRadius: Dp = formaCornerDp(20, LocalCardRoundness.current),
    innerCorner: Dp = formaCornerDp(4, LocalCardRoundness.current),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = formaGroupedItemShape(index, total, cornerRadius, innerCorner)
    FormaGroupedCardContainer(
        shape = shape,
        modifier = modifier,
        containerColor = containerColor,
        content = content
    )
}

/** Clipped, colored container for one item in a grouped card stack. */
@Composable
fun FormaGroupedCardContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor),
        content = content
    )
}

// ---------------------------------------------------------------------------
// FormaGroupScope
// ---------------------------------------------------------------------------

/** DSL scope collecting items for [FormaExpressiveGroup]. */
class FormaGroupScope {
    internal val items = mutableListOf<Pair<Any?, @Composable () -> Unit>>()

    /**
     * Adds one entry to the group. Each entry gets its own frame, position-aware corners and divider.
     *
     * @param key Optional stable key for the entry; defaults to its index.
     * @param content Composable content of the entry.
     */
    fun item(key: Any? = null, content: @Composable () -> Unit) {
        items.add(key to content)
    }
}

// ---------------------------------------------------------------------------
// FormaExpressiveGroup
// ---------------------------------------------------------------------------

/**
 * Grouped container that wraps items in a [FormaFrame]-based visual treatment
 * (card, outlined, divider, or none). Items are collected via [FormaGroupScope.item].
 *
 * Only content added with [FormaGroupScope.item] is framed. Composables called directly in
 * [content] are emitted unframed into the caller:
 * ```
 * FormaExpressiveGroup {
 *     item { FormaListItem(headline = "A") }
 *     item { FormaListItem(headline = "B") }
 * }
 * ```
 */
@Composable
fun FormaExpressiveGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    headerPadding: PaddingValues = PaddingValues(top = 16.dp, bottom = 4.dp),
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    content: @Composable FormaGroupScope.() -> Unit
) {
    val scope = FormaGroupScope()
    scope.content()
    if (scope.items.isEmpty() && title == null && icon == null) return

    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val spacing = net.meekorah.forma.FormaSpacing.groupItemGap()
    val hasContainer = frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (hasContainer) spacing else 0.dp)
    ) {
        if (title != null || icon != null) {
            FormaSectionHeader(
                title = title.orEmpty(),
                icon = icon,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier.padding(headerPadding)
            )
        }
        val total = scope.items.size
        scope.items.forEachIndexed { index, (itemKey, itemLambda) ->
            key(itemKey ?: index) {
                FormaFrame(
                    index = index,
                    total = total,
                    containerColor = containerColor
                ) {
                    itemLambda()
                }
                if (frameStyle == net.meekorah.forma.FormaFrameStyle.Divider && index < total - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = FormaDesign.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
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
// FormaExpressiveCard
// ---------------------------------------------------------------------------

/** Standalone styled card surface with animated press feedback and optional click action. */
@Composable
fun FormaExpressiveCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    shape: Shape? = null,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    isCompact: Boolean = false,
    showCards: Boolean? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val cardsEnabled = showCards ?: (frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined)
    val roundness = LocalCardRoundness.current
    val resolvedShape = shape ?: RoundedCornerShape(formaCornerDp(20, roundness))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (title != null || icon != null) {
            FormaSectionHeader(
                title = title.orEmpty(),
                icon = icon,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
        }
        if (cardsEnabled) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = resolvedShape,
                color = containerColor
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    content()
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                content()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FormaDivider
// ---------------------------------------------------------------------------

/**
 * Thin horizontal divider using the current outline-variant color.
 *
 * @param modifier Modifier applied to the divider.
 * @param color Divider color override.
 * @param visible Explicit visibility override. When `null`, visibility is derived
 *   from [LocalFormaFrameStyle] — shown only in [FormaFrameStyle.Divider] mode.
 */
@Composable
fun FormaDivider(
    modifier: Modifier = Modifier,
    color: Color = FormaDesign.colorScheme.outlineVariant,
    visible: Boolean? = null
) {
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val show = visible ?: (frameStyle == net.meekorah.forma.FormaFrameStyle.Divider ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.None)
    if (show) {
        HorizontalDivider(modifier = modifier, color = color)
    }
}

// ---------------------------------------------------------------------------
// FormaSectionHeader
// ---------------------------------------------------------------------------

/** Section heading with optional leading icon, used above [FormaExpressiveGroup] blocks. */
@Composable
fun FormaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                FormaIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FormaDesign.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            if (title.isNotEmpty()) {
                FormaText(
                    text = title,
                    style = FormaDesign.typography.labelLargeEmphasized,
                    color = FormaDesign.colorScheme.primary
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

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
            .height(52.dp),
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
    size: Dp = 64.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    labelMaxLines: Int = 1
) {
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
                .height(size)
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
    val verticalPadding = if (isCompact) {
        FormaListItemDefaults.CompactVerticalPadding
    } else {
        FormaListItemDefaults.VerticalPadding
    }
    val horizontalPadding = if (isCompact) {
        FormaListItemDefaults.CompactHorizontalPadding
    } else {
        FormaListItemDefaults.HorizontalPadding
    }
    val avatarSize = if (isCompact) {
        FormaListItemDefaults.CompactAvatarSize
    } else {
        FormaListItemDefaults.AvatarSize
    }
    val spacing = if (isCompact) {
        FormaListItemDefaults.CompactSpacing
    } else {
        FormaListItemDefaults.Spacing
    }

    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val elevationStyle = net.meekorah.forma.LocalFormaElevationStyle.current
    val insideFrame = LocalInsideFormaFrame.current

    val baseContainer = when {
        containerColor.isSpecified -> containerColor
        selected -> FormaDesign.colorScheme.secondaryContainer
        !insideFrame && frameStyle == net.meekorah.forma.FormaFrameStyle.Card ->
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

    val surfaceElevation = if (!insideFrame && frameStyle == net.meekorah.forma.FormaFrameStyle.Card) {
        formaElevationDp(elevationStyle)
    } else {
        FormaElevation.Flat
    }
    val surfaceBorder = if (!insideFrame && frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined) {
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
                this.selected = isSelected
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
                .heightIn(min = FormaListItemDefaults.MinHeight)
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

            Column(modifier = Modifier.weight(1f)) {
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

// ---------------------------------------------------------------------------
// FormaSwitch
// ---------------------------------------------------------------------------

/** Standalone switch composable with Forma motion presets. */
@Composable
fun FormaSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = if (checked) {
            {
                FormaIcon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        } else {
            null
        }
    )
}

// ---------------------------------------------------------------------------
// FormaSwitchListItem
// ---------------------------------------------------------------------------

/** List item with an integrated toggle switch as trailing element. */
@Composable
fun FormaSwitchListItem(
    headline: String,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    headlineMaxLines: Int = 3,
    supportingMaxLines: Int = Int.MAX_VALUE
) {
    FormaListItem(
        headline = headline,
        supporting = supporting,
        leadingIcon = leadingIcon,
        onClick = { onCheckedChange(!checked) },
        modifier = modifier,
        enabled = enabled,
        toggled = checked,
        role = Role.Switch,
        headlineMaxLines = headlineMaxLines,
        supportingMaxLines = supportingMaxLines,
        trailingContent = {
            FormaSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled
            )
        }
    )
}

// ---------------------------------------------------------------------------
// FormaSelectListItem
// ---------------------------------------------------------------------------

/**
 * List item that opens a selection for [options] and reports the chosen value via [onValueChange].
 *
 * The selection UI is, in order of precedence: [onShowSelection] (host shows its own UI),
 * [selectionDialog], or a default [FormaSelectionDialog] listing [options].
 */
@Composable
fun FormaSelectListItem(
    headline: String,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    options: List<Pair<String, Int>>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    preview: (@Composable (Int) -> Unit)? = null,
    headlineMaxLines: Int = 3,
    supportingMaxLines: Int = Int.MAX_VALUE,
    selectOptionDescription: String = stringResource(R.string.forma_select_option),
    onShowSelection: (() -> Unit)? = null,
    selectionDialog: (@Composable (onDismiss: () -> Unit) -> Unit)? = null
) {
    var showSelectionScreen by remember { mutableStateOf(false) }

    FormaListItem(
        headline = headline,
        supporting = supporting,
        leadingIcon = leadingIcon,
        onClick = {
            if (onShowSelection != null) {
                onShowSelection()
            } else {
                showSelectionScreen = true
            }
        },
        modifier = modifier,
        enabled = enabled,
        headlineMaxLines = headlineMaxLines,
        supportingMaxLines = supportingMaxLines,
        trailingContent = {
            if (preview != null) {
                preview(selectedValue)
                Spacer(modifier = Modifier.width(FormaListItemDefaults.TrailingSpacing))
            }
            FormaIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = selectOptionDescription,
                tint = FormaDesign.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(FormaListItemDefaults.TrailingIconSize)
            )
        }
    )

    if (showSelectionScreen) {
        val dismiss = { showSelectionScreen = false }
        if (selectionDialog != null) {
            selectionDialog(dismiss)
        } else {
            FormaSelectionDialog(
                onDismissRequest = dismiss,
                title = headline,
                items = options,
                itemLabel = { it.first },
                onItemSelected = { onValueChange(it.second) },
                isSelected = { it.second == selectedValue }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaFilterChip
// ---------------------------------------------------------------------------

/** Filter chip with animated check icon, shape morphing, and color transitions. */
@Composable
fun FormaFilterChip(
    label: String,
    selected: Boolean,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isAllFilter: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val roundness = LocalCardRoundness.current
    FilterChip(
        selected = selected,
        onClick = { onClick(label) },
        label = {
            FormaText(
                text = label,
                style = if (selected) {
                    FormaDesign.typography.labelLargeEmphasized
                } else {
                    FormaDesign.typography.labelLarge
                }
            )
        },
        shapes = FilterChipDefaults.shapes(
            shape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseLargeIncreased, roundness)),
            selectedShape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseSmall, roundness)),
            pressedShape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseExtraSmall, roundness))
        ),
        modifier = modifier,
        enabled = enabled,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = FormaDesign.colorScheme.surfaceContainerLow,
            labelColor = FormaDesign.colorScheme.onSurfaceVariant,
            iconColor = FormaDesign.colorScheme.onSurfaceVariant,
            selectedContainerColor = FormaDesign.colorScheme.primary,
            selectedLabelColor = FormaDesign.colorScheme.onPrimary,
            selectedLeadingIconColor = FormaDesign.colorScheme.onPrimary
        ),
        leadingIcon = leadingIcon ?: if (isAllFilter) {
            {
                FormaIcon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            null
        },
        border = null,
        elevation = null
    )
}

/**
 * Overload accepting a composable [label] lambda for dynamic content
 * (e.g. labels with live counts or formatted text).
 */
@Composable
fun FormaFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val roundness = LocalCardRoundness.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        shapes = FilterChipDefaults.shapes(
            shape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseLargeIncreased, roundness)),
            selectedShape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseSmall, roundness)),
            pressedShape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseExtraSmall, roundness))
        ),
        modifier = modifier,
        enabled = enabled,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = FormaDesign.colorScheme.surfaceContainerLow,
            labelColor = FormaDesign.colorScheme.onSurfaceVariant,
            iconColor = FormaDesign.colorScheme.onSurfaceVariant,
            selectedContainerColor = FormaDesign.colorScheme.primary,
            selectedLabelColor = FormaDesign.colorScheme.onPrimary,
            selectedLeadingIconColor = FormaDesign.colorScheme.onPrimary
        ),
        leadingIcon = leadingIcon,
        border = null,
        elevation = null
    )
}

// ---------------------------------------------------------------------------
// FormaToggleButton
// ---------------------------------------------------------------------------

/** Segmented-style toggle button that morphs shape and color on selection. */
@Composable
fun FormaToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        shapes = ToggleButtonDefaults.shapes(
            shape = FormaDesign.shapes.largeIncreased,
            pressedShape = FormaDesign.shapes.small,
            checkedShape = FormaDesign.shapes.extraLarge
        )
    ) {
        if (icon != null) {
            FormaIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(ToggleButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ToggleButtonDefaults.IconSpacing))
        }
        FormaText(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------------------------------------------------------------------------
// FormaSegmentedOptionRow
// ---------------------------------------------------------------------------

/** Horizontal row of [FormaToggleButton]s forming a segmented control. */
@Composable
fun FormaSegmentedOptionRow(
    options: List<Pair<String, Int>>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    optionIcon: ((Int) -> ImageVector?)? = null,
    enabled: Boolean = true
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            val optionValue = option.second
            val isSelected = optionValue == selectedValue
            val glyph = optionIcon?.invoke(optionValue)
            SegmentedButton(
                selected = isSelected,
                onClick = { onValueChange(optionValue) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                icon = {
                    if (glyph != null) {
                        FormaIcon(
                            imageVector = glyph,
                            contentDescription = null,
                            modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                        )
                    } else {
                        SegmentedButtonDefaults.Icon(active = isSelected)
                    }
                },
                label = {
                    FormaText(
                        text = option.first,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaOptionRow
// ---------------------------------------------------------------------------

/** List item with a radio-style segmented selector as trailing content. */
@Composable
fun FormaOptionRow(
    headline: String,
    options: List<Pair<String, Int>>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    optionIcon: ((Int) -> ImageVector?)? = null,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaListItemDefaults.HorizontalPadding,
                vertical = FormaListItemDefaults.VerticalPadding
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
            }
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle(),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        FormaSegmentedOptionRow(
            options = options,
            selectedValue = selectedValue,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            optionIcon = optionIcon,
            enabled = enabled
        )
    }
}

// ---------------------------------------------------------------------------
// FormaPreviewTileDefaults & FormaPreviewTile
// ---------------------------------------------------------------------------

/** Default dimensions for preview tiles. */
object FormaPreviewTileDefaults {
    val Width: Dp = 108.dp
    val PreviewHeight: Dp = 84.dp
    val BadgeSize: Dp = 22.dp
    val BadgeIconSize: Dp = 14.dp
    val Spacing: Dp = 12.dp
}

/** Square tile used in visual option grids (e.g. palette, shape, frame-style pickers). */
@Composable
fun FormaPreviewTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    width: Dp = FormaPreviewTileDefaults.Width,
    previewHeight: Dp = FormaPreviewTileDefaults.PreviewHeight,
    enabled: Boolean = true,
    previewContainerColor: Color = FormaDesign.colorScheme.surfaceContainerHighest,
    showCheckmark: Boolean = false,
    selectedItemDescription: String = stringResource(R.string.forma_selected),
    content: @Composable BoxScope.() -> Unit
) {
    val roundness = LocalCardRoundness.current
    val cornerTarget = if (selected) {
        formaCornerDp(FormaShapeDefaults.BaseExtraLargeIncreased, roundness)
    } else {
        formaCornerDp(FormaShapeDefaults.BaseLarge, roundness)
    }
    val corner by animateDpAsState(
        targetValue = cornerTarget,
        animationSpec = FormaMotion.shapeMorph(),
        label = "FormaPreviewTileCorner"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = FormaMotion.pressFeedback(),
        label = "FormaPreviewTileBorder"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.primary
        } else {
            FormaDesign.colorScheme.outlineVariant
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaPreviewTileBorderColor"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = FormaMotion.spatialFast(),
        label = "FormaPreviewTileBadge"
    )
    val shape = RoundedCornerShape(corner)

    Column(
        modifier = modifier
            .width(width)
            .clickable(
                enabled = enabled,
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            Surface(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewHeight),
                shape = shape,
                color = previewContainerColor,
                border = BorderStroke(borderWidth, borderColor),
                shadowElevation = FormaElevation.Flat
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                    content = content
                )
            }
            if (showCheckmark && badgeScale > 0f) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(FormaPreviewTileDefaults.BadgeSize * badgeScale),
                    shape = FormaShapeDefaults.Full,
                    color = FormaDesign.colorScheme.primary,
                    contentColor = FormaDesign.colorScheme.onPrimary,
                    shadowElevation = FormaElevation.Flat
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = selectedItemDescription,
                            modifier = Modifier.size(FormaPreviewTileDefaults.BadgeIconSize * badgeScale)
                        )
                    }
                }
            }
        }
        FormaText(
            text = label,
            style = if (selected) {
                FormaDesign.typography.labelSmall
            } else {
                FormaDesign.typography.labelSmall
            },
            color = if (selected) {
                FormaDesign.colorScheme.primary
            } else {
                FormaDesign.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (supporting != null) {
            FormaText(
                text = supporting,
                style = FormaDesign.typography.labelSmall,
                color = FormaDesign.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaAvatarShapeSelectorRow (without highlight pulse logic)
// ---------------------------------------------------------------------------

/** Horizontally scrollable avatar-shape picker with animated selection. */
@Composable
fun FormaAvatarShapeSelectorRow(
    headline: String,
    supporting: String?,
    options: List<Pair<String, Int>>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = FormaListItemDefaults.VerticalPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FormaListItemDefaults.HorizontalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormaLeadingIconTile(icon = Icons.Outlined.AccountBox)
            Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            val currentShape = formaAvatarShape(selectedValue)
            Surface(
                modifier = Modifier.size(44.dp),
                shape = currentShape,
                color = FormaDesign.colorScheme.primaryContainer,
                contentColor = FormaDesign.colorScheme.onPrimaryContainer,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    FormaText(
                        text = "R",
                        style = FormaDesign.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = FormaListItemDefaults.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(options) { (label, shapeIndex) ->
                val selected = shapeIndex == selectedValue
                val shape = formaAvatarShape(shapeIndex)

                FormaPreviewTile(
                    label = label,
                    selected = selected,
                    onClick = { onValueChange(shapeIndex) },
                    width = 88.dp,
                    previewHeight = 72.dp
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .then(
                                if (!selected) Modifier.border(
                                    width = 1.5.dp,
                                    color = FormaDesign.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = shape
                                ) else Modifier
                            )
                            .background(
                                color = if (selected) FormaDesign.colorScheme.primary else FormaDesign.colorScheme.surfaceContainerLow,
                                shape = shape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaText(
                            text = "R",
                            style = FormaDesign.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) FormaDesign.colorScheme.onPrimary else FormaDesign.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FormaVisualOptionSelectorRow (without highlight pulse logic)
// ---------------------------------------------------------------------------

/** Generic visual option picker row with preview tiles and label. */
@Composable
fun FormaVisualOptionSelectorRow(
    headline: String,
    options: List<Pair<String, Int>>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    tileWidth: Dp = 72.dp,
    tileHeight: Dp = 56.dp,
    optionContent: @Composable BoxScope.(Int, Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = FormaListItemDefaults.VerticalPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FormaListItemDefaults.HorizontalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
            }
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = FormaListItemDefaults.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(options) { (label, value) ->
                val selected = value == selectedValue

                FormaPreviewTile(
                    label = label,
                    selected = selected,
                    onClick = { onValueChange(value) },
                    width = tileWidth,
                    previewHeight = tileHeight
                ) {
                    optionContent(value, selected)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FormaInteractiveRoundnessSlider (without highlight pulse, with formatCornerLabel)
// ---------------------------------------------------------------------------

/** Slider for adjusting card corner roundness with a live shape preview. */
@Composable
fun FormaInteractiveRoundnessSlider(
    headline: String,
    supporting: String?,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    formatCornerLabel: (Int) -> String = { "$it dp" }
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaListItemDefaults.HorizontalPadding,
                vertical = FormaListItemDefaults.VerticalPadding
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FormaLeadingIconTile(icon = Icons.Outlined.RoundedCorner)
            Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle()
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(value.coerceAtLeast(5f).dp),
            color = FormaDesign.colorScheme.primaryContainer,
            contentColor = FormaDesign.colorScheme.onPrimaryContainer,
            border = BorderStroke(2.dp, FormaDesign.colorScheme.primary)
        ) {
            Box(contentAlignment = Alignment.Center) {
                FormaText(
                    text = formatCornerLabel(value.roundToInt()),
                    style = FormaDesign.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ---------------------------------------------------------------------------
// FormaPreviewTileRow
// ---------------------------------------------------------------------------

/** Horizontal row of composable preview tiles with consistent spacing. */
@Composable
fun FormaPreviewTileRow(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(FormaPreviewTileDefaults.Spacing),
        verticalAlignment = Alignment.Top,
        content = content
    )
}

// ---------------------------------------------------------------------------
// FormaSliderListItem
// ---------------------------------------------------------------------------

/** List item with an embedded slider for numeric settings. */
@Composable
fun FormaSliderListItem(
    headline: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueLabel: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val readout = valueLabel ?: String.format(Locale.getDefault(), "%d", value.roundToInt())
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaListItemDefaults.HorizontalPadding,
                vertical = FormaListItemDefaults.VerticalPadding
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
            }
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle(),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(FormaListItemDefaults.TrailingSpacing))
            FormaText(
                text = readout,
                style = FormaDesign.typography.titleMediumEmphasized,
                color = FormaDesign.colorScheme.primary,
                maxLines = 1
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished
        )
    }
}

// ---------------------------------------------------------------------------
// formaSwatchPalette
// ---------------------------------------------------------------------------

/** Generates a list of evenly-spaced hue swatches for color picker display. */
@Composable
fun formaSwatchPalette(count: Int = 12): List<Color> {
    val dark = FormaDesign.colorScheme.surface.luminance() < 0.5f
    return remember(count, dark) {
        List(count) { index ->
            val hue = index * (360f / count)
            Color(
                androidx.core.graphics.ColorUtils.HSLToColor(
                    floatArrayOf(
                        hue,
                        if (dark) 0.55f else 0.68f,
                        if (dark) 0.62f else 0.46f
                    )
                )
            )
        }
    }
}

// ---------------------------------------------------------------------------
// FormaColorSwatchRow
// ---------------------------------------------------------------------------

/** Horizontal scrollable row of circular color swatches with selection animation. */
@Composable
fun FormaColorSwatchRow(
    colors: List<Color>,
    selectedColor: Color?,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
    swatchSize: Dp = 44.dp,
    enabled: Boolean = true,
    selectedItemDescription: String = stringResource(R.string.forma_selected),
    swatchContentDescription: ((Color) -> String)? = null,
    leadingContent: (@Composable RowScope.() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
        }
        colors.forEach { swatch ->
            key(swatch.value) {
                val isSelected = selectedColor != null && selectedColor == swatch
                val progress by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = FormaMotion.shapeMorph(),
                    label = "FormaSwatchMorph"
                )
                val swatchShape = rememberFormaMorphShape(
                    FormaMaterialShapes.Circle,
                    FormaMaterialShapes.Cookie9Sided
                ) { progress }
                val onSwatch = if (swatch.luminance() > 0.5f) {
                    FormaDesign.colorScheme.scrim
                } else {
                    FormaDesign.colorScheme.surface
                }
                Surface(
                    selected = isSelected,
                    onClick = { onColorSelected(swatch) },
                    enabled = enabled,
                    modifier = Modifier
                        .size(swatchSize)
                        .semantics {
                            val description = swatchContentDescription?.invoke(swatch)
                            if (description != null) {
                                this.contentDescription = description
                            }
                        },
                    shape = swatchShape,
                    color = swatch,
                    contentColor = onSwatch,
                    shadowElevation = FormaElevation.Flat
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (progress > 0f) {
                            FormaIcon(
                                imageVector = Icons.Default.Check,
                                contentDescription = selectedItemDescription,
                                modifier = Modifier.size(20.dp * progress)
                            )
                        }
                    }
                }
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
