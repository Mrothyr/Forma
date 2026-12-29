/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.shape.FormaShapeDefaults
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.FormaSpacing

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
                horizontal = FormaSpacing.horizontalPadding(),
                vertical = FormaSpacing.itemVerticalPadding()
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                FormaLeadingIconTile(icon = leadingIcon)
                Spacer(modifier = Modifier.width(FormaSpacing.itemSpacing()))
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
