/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import net.meekorah.forma.FormaColorMode
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaPaletteStyle
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaVersion
import net.meekorah.forma.component.FormaDialog
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaOptionRow
import net.meekorah.forma.component.FormaSectionHeader
import net.meekorah.forma.component.FormaSegmentedOptionRow
import net.meekorah.forma.component.FormaSelectionDialog
import net.meekorah.forma.component.FormaSliderListItem
import net.meekorah.forma.component.FormaSwitchListItem
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTextField
import net.meekorah.forma.toJson
import net.meekorah.forma.FormaSpacing

private const val MinCardRoundness = 5
private const val MaxCardRoundness = 32

@Composable
fun ThemeTab(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = FormaSpacing.horizontalPadding()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        item { FormaSectionHeader(title = stringResource(R.string.section_presets), icon = Icons.Outlined.Palette) }
        item { PresetPicker(state, onEvent) }

        item { FormaSectionHeader(title = stringResource(R.string.section_color), icon = Icons.Outlined.ColorLens) }
        item { ColorControls(state, onEvent) }

        item { FormaSectionHeader(title = stringResource(R.string.section_layout), icon = Icons.Outlined.GridView) }
        item { LayoutControls(state, onEvent) }

        item { FormaSectionHeader(title = stringResource(R.string.section_avatars), icon = Icons.Outlined.Tune) }
        item { AvatarControls(state, onEvent) }

        item { FormaSectionHeader(title = stringResource(R.string.section_json), icon = Icons.Outlined.Code) }
        item { JsonSection(state, onEvent) }

        item {
            FormaText(
                text = stringResource(R.string.forma_version, FormaVersion.NAME),
                style = FormaDesign.textStyles.labelSmall,
                color = FormaDesign.colors.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun PresetPicker(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    val presetEntries = FormaPresets.all.entries.toList()
    // -1 when the config was tweaked and matches no preset: nothing is highlighted.
    val currentIndex = presetEntries.indexOfFirst { it.value == state }
    val options = presetEntries.mapIndexed { index, entry -> presetLabel(entry.key) to index }

    FormaExpressiveGroup {
        item {
            FormaSegmentedOptionRow(
                options = options,
                selectedValue = currentIndex,
                onValueChange = { index -> onEvent(ThemeEvent.SelectPreset(presetEntries[index].key)) },
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
    }
}

@Composable
private fun ColorControls(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    var showPaletteDialog by remember { mutableStateOf(false) }
    val paletteLabels = FormaPaletteStyle.entries.associateWith { it.label() }
    val colorModeOptions = FormaColorMode.entries.mapIndexed { index, mode -> mode.label() to index }

    FormaExpressiveGroup {
        item {
            FormaListItem(
                headline = stringResource(R.string.palette_style),
                supporting = state.paletteStyle.label(),
                leadingIcon = Icons.Outlined.Palette,
                onClick = { showPaletteDialog = true }
            )
        }
        item {
            FormaOptionRow(
                headline = stringResource(R.string.color_mode),
                options = colorModeOptions,
                selectedValue = state.colorMode.ordinal,
                onValueChange = { index -> onEvent(ThemeEvent.SetColorMode(FormaColorMode.entries[index])) },
                leadingIcon = Icons.Outlined.DarkMode
            )
        }
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.dynamic_color),
                supporting = stringResource(R.string.dynamic_color_summary),
                leadingIcon = Icons.Outlined.ColorLens,
                checked = state.useDynamicColor,
                onCheckedChange = { onEvent(ThemeEvent.SetDynamicColor(it)) }
            )
        }
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.amoled_mode),
                supporting = stringResource(R.string.amoled_mode_summary),
                leadingIcon = Icons.Outlined.DarkMode,
                checked = state.amoledMode,
                onCheckedChange = { onEvent(ThemeEvent.SetAmoledMode(it)) }
            )
        }
    }

    if (showPaletteDialog) {
        FormaSelectionDialog(
            onDismissRequest = { showPaletteDialog = false },
            title = stringResource(R.string.palette_style),
            items = FormaPaletteStyle.entries.toList(),
            itemLabel = { paletteLabels.getValue(it) },
            isSelected = { it == state.paletteStyle },
            onItemSelected = { onEvent(ThemeEvent.SetPaletteStyle(it)) }
        )
    }
}

@Composable
private fun LayoutControls(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    val densityOptions = FormaDensity.entries.mapIndexed { index, density -> density.label() to index }
    val frameOptions = FormaFrameStyle.entries.mapIndexed { index, frame -> frame.label() to index }
    val elevationOptions = FormaElevationStyle.entries.mapIndexed { index, style -> style.label() to index }

    FormaExpressiveGroup {
        item {
            FormaOptionRow(
                headline = stringResource(R.string.density),
                supporting = stringResource(R.string.density_summary),
                options = densityOptions,
                selectedValue = state.density.ordinal,
                onValueChange = { index -> onEvent(ThemeEvent.SetDensity(FormaDensity.entries[index])) },
                leadingIcon = Icons.Outlined.Straighten
            )
        }
        item {
            FormaOptionRow(
                headline = stringResource(R.string.frame_style),
                options = frameOptions,
                selectedValue = state.groupFrameStyle.ordinal,
                onValueChange = { index -> onEvent(ThemeEvent.SetFrameStyle(FormaFrameStyle.entries[index])) },
                leadingIcon = Icons.Outlined.GridView
            )
        }
        item {
            FormaOptionRow(
                headline = stringResource(R.string.elevation),
                options = elevationOptions,
                selectedValue = state.elevationStyle.ordinal,
                onValueChange = { index -> onEvent(ThemeEvent.SetElevationStyle(FormaElevationStyle.entries[index])) },
                leadingIcon = Icons.Outlined.Layers
            )
        }
        item {
            FormaSliderListItem(
                headline = stringResource(R.string.card_roundness),
                value = state.cardRoundness.toFloat(),
                onValueChange = { onEvent(ThemeEvent.SetCardRoundness(it.roundToInt())) },
                leadingIcon = Icons.Outlined.RoundedCorner,
                valueRange = MinCardRoundness.toFloat()..MaxCardRoundness.toFloat(),
                steps = MaxCardRoundness - MinCardRoundness - 1,
                valueLabel = stringResource(R.string.dp_value, state.cardRoundness)
            )
        }
    }
}

@Composable
private fun AvatarControls(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    FormaExpressiveGroup {
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.colorful_avatars),
                supporting = stringResource(R.string.colorful_avatars_summary),
                checked = state.colorfulAvatars,
                onCheckedChange = { onEvent(ThemeEvent.SetColorfulAvatars(it)) }
            )
        }
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.gradient_avatars),
                supporting = stringResource(R.string.gradient_avatars_summary),
                checked = state.gradientAvatars,
                onCheckedChange = { onEvent(ThemeEvent.SetGradientAvatars(it)) },
                enabled = state.colorfulAvatars
            )
        }
    }
}

@Composable
private fun JsonSection(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }

    FormaExpressiveGroup {
        item {
            FormaListItem(
                headline = stringResource(R.string.export_json),
                supporting = stringResource(R.string.export_json_summary),
                leadingIcon = Icons.Outlined.Code,
                onClick = { showExportDialog = true }
            )
        }
        item {
            FormaListItem(
                headline = stringResource(R.string.import_json),
                supporting = stringResource(R.string.import_json_summary),
                leadingIcon = Icons.Outlined.Code,
                onClick = {
                    importText = ""
                    importError = null
                    showImportDialog = true
                }
            )
        }
    }

    if (showExportDialog) {
        FormaDialog(
            onDismissRequest = { showExportDialog = false },
            title = stringResource(R.string.config_json_title),
            confirmAction = FormaDialogAction(
                label = stringResource(R.string.action_close),
                onClick = {}
            )
        ) {
            FormaText(
                text = state.toJson(),
                style = FormaDesign.textStyles.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showImportDialog) {
        val invalidJson = stringResource(R.string.invalid_json)
        FormaDialog(
            onDismissRequest = { showImportDialog = false },
            title = stringResource(R.string.import_json),
            confirmAction = FormaDialogAction(
                label = stringResource(R.string.action_apply),
                dismissOnClick = false,
                onClick = {
                    try {
                        onEvent(ThemeEvent.ImportJson(importText))
                        showImportDialog = false
                    } catch (e: IllegalArgumentException) {
                        // Thrown by the JSON parser (SerializationException) for invalid input.
                        importError = e.message ?: invalidJson
                    }
                }
            ),
            dismissAction = FormaDialogAction(
                label = stringResource(R.string.action_cancel),
                onClick = {}
            )
        ) {
            FormaTextField(
                value = importText,
                onValueChange = {
                    importText = it
                    importError = null
                },
                label = stringResource(R.string.paste_json),
                isError = importError != null,
                supportingText = importError,
                minLines = 4,
                maxLines = 10
            )
        }
    }
}
