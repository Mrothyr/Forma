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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.components.R
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.FormaMaterialShapes
import net.meekorah.forma.shape.FormaShapeDefaults
import net.meekorah.forma.shape.formaAvatarShape
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.shape.rememberFormaMorphShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import net.meekorah.forma.FormaSpacing

// ---------------------------------------------------------------------------
// FormaPreviewTileDefaults & FormaPreviewTile
// ---------------------------------------------------------------------------

/** Default dimensions for preview tiles. */
object FormaPreviewTileDefaults {
    /** Default tile width. */
    val Width: Dp = 108.dp
    /** Default height of the preview area. */
    val PreviewHeight: Dp = 84.dp
    /** Size of the selection badge. */
    val BadgeSize: Dp = 22.dp
    /** Icon size inside the selection badge. */
    val BadgeIconSize: Dp = 14.dp
    /** Gap between tiles. */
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
            // The whole tile (preview and label) is the single selectable target for accessibility.
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            // The preview surface only supplies the ripple; its own click semantics would duplicate the tile's.
            Surface(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewHeight)
                    .clearAndSetSemantics { },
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
                FormaDesign.typography.labelSmallEmphasized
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
            .padding(vertical = FormaSpacing.itemVerticalPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FormaSpacing.horizontalPadding()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormaLeadingIconTile(icon = Icons.Outlined.AccountBox)
            Spacer(modifier = Modifier.width(FormaSpacing.itemSpacing()))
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
            contentPadding = PaddingValues(horizontal = FormaSpacing.horizontalPadding()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(options, key = { it.second }) { (label, shapeIndex) ->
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
            .padding(vertical = FormaSpacing.itemVerticalPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FormaSpacing.horizontalPadding()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(FormaSpacing.itemSpacing()))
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
            contentPadding = PaddingValues(horizontal = FormaSpacing.horizontalPadding()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(options, key = { it.second }) { (label, value) ->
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
                horizontal = FormaSpacing.horizontalPadding(),
                vertical = FormaSpacing.itemVerticalPadding()
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FormaLeadingIconTile(icon = Icons.Outlined.RoundedCorner)
            Spacer(modifier = Modifier.width(FormaSpacing.itemSpacing()))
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
