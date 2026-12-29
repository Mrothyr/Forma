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
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaColorMode
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaPaletteStyle
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaVersion
import net.meekorah.forma.component.FormaDialog
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaSectionHeader
import net.meekorah.forma.component.FormaSegmentedOptionRow
import net.meekorah.forma.component.FormaSelectionDialog
import net.meekorah.forma.component.FormaSliderListItem
import net.meekorah.forma.component.FormaSwitchListItem
import net.meekorah.forma.toJson

@Composable
fun ThemeTab(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        // ── Presets ──────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Presets", icon = Icons.Outlined.Palette) }
        item { PresetPicker(state, onEvent) }

        // ── Color ────────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Color", icon = Icons.Outlined.ColorLens) }
        item { ColorControls(state, onEvent) }

        // ── Layout ───────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Layout", icon = Icons.Outlined.GridView) }
        item { LayoutControls(state, onEvent) }

        // ── Avatar ───────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Avatars", icon = Icons.Outlined.Tune) }
        item { AvatarControls(state, onEvent) }

        // ── JSON ─────────────────────────────────────────────────────
        item { FormaSectionHeader(title = "JSON", icon = Icons.Outlined.Code) }
        item { JsonSection(state, onEvent) }

        // ── Version ──────────────────────────────────────────────────
        item {
            Text(
                text = "Forma ${FormaVersion.NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    val options = presetEntries.mapIndexed { index, entry -> entry.key to index }

    FormaExpressiveGroup {
        item {
            FormaSegmentedOptionRow(
                options = options,
                selectedValue = currentIndex,
                onValueChange = { index ->
                    onEvent(ThemeEvent.SelectPreset(presetEntries[index].key))
                },
                modifier = Modifier.padding(16.dp)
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

    FormaExpressiveGroup {
        item {
            // Palette style
        }
        item {
            FormaListItem(
                headline = "Palette Style",
                supporting = state.paletteStyle.name,
                leadingIcon = Icons.Outlined.Palette,
                onClick = { showPaletteDialog = true }
            )
        }
        item {

        }
        item {
            // Color mode
        }
        val colorModeOptions = FormaColorMode.entries.mapIndexed { index, mode -> mode.name to index }
        item {
            FormaSegmentedOptionRow(
                options = colorModeOptions,
                selectedValue = state.colorMode.ordinal,
                onValueChange = { index ->
                    onEvent(ThemeEvent.SetColorMode(FormaColorMode.entries[index]))
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {

        }
        item {
            // Dynamic color toggle
        }
        item {
            FormaSwitchListItem(
                headline = "Dynamic Color",
                supporting = "Use wallpaper-based colors",
                checked = state.useDynamicColor,
                onCheckedChange = { onEvent(ThemeEvent.SetDynamicColor(it)) }
            )
        }
        item {

        }
        item {
            // AMOLED mode
        }
        item {
            FormaSwitchListItem(
                headline = "AMOLED Mode",
                supporting = "Pure black background in dark theme",
                leadingIcon = Icons.Outlined.DarkMode,
                checked = state.amoledMode,
                onCheckedChange = { onEvent(ThemeEvent.SetAmoledMode(it)) }
            )
        }
    }

    if (showPaletteDialog) {
        FormaSelectionDialog(
            onDismissRequest = { showPaletteDialog = false },
            title = "Palette Style",
            items = FormaPaletteStyle.entries.toList(),
            itemLabel = { it.name },
            onItemSelected = {
                onEvent(ThemeEvent.SetPaletteStyle(it))
                showPaletteDialog = false
            }
        )
    }
}

@Composable
private fun LayoutControls(
    state: FormaConfigSnapshot,
    onEvent: (ThemeEvent) -> Unit
) {
    FormaExpressiveGroup {
        item {
            // Density
        }
        val densityOptions = FormaDensity.entries.mapIndexed { index, d -> d.name to index }
        item {
            FormaSectionHeader(title = "Density", icon = Icons.Outlined.Straighten)
        }
        item {
            FormaSegmentedOptionRow(
                options = densityOptions,
                selectedValue = state.density.ordinal,
                onValueChange = { index ->
                    onEvent(ThemeEvent.SetDensity(FormaDensity.entries[index]))
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {

        }
        item {
            // Frame style
        }
        val frameOptions = FormaFrameStyle.entries.mapIndexed { index, f -> f.name to index }
        item {
            FormaSectionHeader(title = "Frame Style")
        }
        item {
            FormaSegmentedOptionRow(
                options = frameOptions,
                selectedValue = state.groupFrameStyle.ordinal,
                onValueChange = { index ->
                    onEvent(ThemeEvent.SetFrameStyle(FormaFrameStyle.entries[index]))
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {

        }
        item {
            // Elevation
        }
        val elevationOptions = FormaElevationStyle.entries.mapIndexed { index, e -> e.name to index }
        item {
            FormaSectionHeader(title = "Elevation")
        }
        item {
            FormaSegmentedOptionRow(
                options = elevationOptions,
                selectedValue = state.elevationStyle.ordinal,
                onValueChange = { index ->
                    onEvent(ThemeEvent.SetElevationStyle(FormaElevationStyle.entries[index]))
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        item {

        }
        item {
            // Card roundness
        }
        item {
            FormaSliderListItem(
                headline = "Card Roundness",
                value = state.cardRoundness.toFloat(),
                onValueChange = { onEvent(ThemeEvent.SetCardRoundness(it.toInt())) },
                leadingIcon = Icons.Outlined.RoundedCorner,
                valueRange = 5f..32f,
                steps = 26,
                valueLabel = "${state.cardRoundness} dp"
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
                headline = "Colorful Avatars",
                supporting = "Use palette-derived avatar backgrounds",
                checked = state.colorfulAvatars,
                onCheckedChange = { onEvent(ThemeEvent.SetColorfulAvatars(it)) }
            )
        }
        item {
            FormaSwitchListItem(
                headline = "Gradient Avatars",
                supporting = "Apply gradient effect (requires colorful)",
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
                headline = "Export JSON",
                supporting = "View current config as JSON",
                leadingIcon = Icons.Outlined.Code,
                onClick = { showExportDialog = true }
            )
        }
        item {
            FormaListItem(
                headline = "Import JSON",
                supporting = "Load config from JSON",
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
            title = "Config JSON",
            confirmAction = FormaDialogAction(
                label = "Close",
                onClick = { showExportDialog = false }
            )
        ) {
            Text(
                text = state.toJson(),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showImportDialog) {
        FormaDialog(
            onDismissRequest = { showImportDialog = false },
            title = "Import JSON",
            confirmAction = FormaDialogAction(
                label = "Apply",
                dismissOnClick = false,
                onClick = {
                    try {
                        onEvent(ThemeEvent.ImportJson(importText))
                        showImportDialog = false
                    } catch (e: IllegalArgumentException) {
                        // Thrown by the JSON parser (SerializationException) for invalid input.
                        importError = e.message ?: "Invalid JSON"
                    }
                }
            ),
            dismissAction = FormaDialogAction(
                label = "Cancel",
                onClick = { showImportDialog = false }
            )
        ) {
            OutlinedTextField(
                value = importText,
                onValueChange = {
                    importText = it
                    importError = null
                },
                label = { Text("Paste JSON") },
                isError = importError != null,
                supportingText = importError?.let { error -> { Text(error) } },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 10
            )
        }
    }
}
