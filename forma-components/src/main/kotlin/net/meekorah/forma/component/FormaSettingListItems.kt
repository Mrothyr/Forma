/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.components.R
import net.meekorah.forma.FormaSpacing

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
        onClickLabel = selectOptionDescription,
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
                contentDescription = null,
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
    val readout = valueLabel ?: defaultSliderReadout(value, valueRange)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaSpacing.horizontalPadding(),
                vertical = FormaSpacing.itemVerticalPadding()
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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

/** Two decimals for ranges of at most 1 (where rounding to an integer would show only the ends), else a whole number. */
private fun defaultSliderReadout(value: Float, valueRange: ClosedFloatingPointRange<Float>): String =
    if (valueRange.endInclusive - valueRange.start <= 1f) {
        String.format(Locale.getDefault(), "%.2f", value)
    } else {
        String.format(Locale.getDefault(), "%d", value.roundToInt())
    }
