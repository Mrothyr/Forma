/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.FormaColorMode
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaPaletteStyle

/** Localized display names of the config enums and presets; the library itself carries no UI labels. */

@StringRes
private fun FormaPaletteStyle.labelRes(): Int = when (this) {
    FormaPaletteStyle.TonalSpot -> R.string.palette_tonal_spot
    FormaPaletteStyle.Expressive -> R.string.palette_expressive
    FormaPaletteStyle.Neutral -> R.string.palette_neutral
    FormaPaletteStyle.Vibrant -> R.string.palette_vibrant
    FormaPaletteStyle.FruitSalad -> R.string.palette_fruit_salad
    FormaPaletteStyle.Rainbow -> R.string.palette_rainbow
    FormaPaletteStyle.Content -> R.string.palette_content
    FormaPaletteStyle.Fidelity -> R.string.palette_fidelity
    FormaPaletteStyle.Monochrome -> R.string.palette_monochrome
    FormaPaletteStyle.BigClock -> R.string.palette_big_clock
    FormaPaletteStyle.Candy -> R.string.palette_candy
    FormaPaletteStyle.DeepOcean -> R.string.palette_deep_ocean
    FormaPaletteStyle.SunsetGlow -> R.string.palette_sunset_glow
}

@StringRes
private fun FormaColorMode.labelRes(): Int = when (this) {
    FormaColorMode.SYSTEM -> R.string.color_mode_system
    FormaColorMode.LIGHT -> R.string.color_mode_light
    FormaColorMode.DARK -> R.string.color_mode_dark
}

@StringRes
private fun FormaDensity.labelRes(): Int = when (this) {
    FormaDensity.Compact -> R.string.density_compact
    FormaDensity.Standard -> R.string.density_standard
    FormaDensity.Comfortable -> R.string.density_comfortable
}

@StringRes
private fun FormaFrameStyle.labelRes(): Int = when (this) {
    FormaFrameStyle.Card -> R.string.frame_card
    FormaFrameStyle.Outlined -> R.string.frame_outlined
    FormaFrameStyle.Divider -> R.string.frame_divider
    FormaFrameStyle.None -> R.string.frame_none
}

@StringRes
private fun FormaElevationStyle.labelRes(): Int = when (this) {
    FormaElevationStyle.Flat -> R.string.elevation_flat
    FormaElevationStyle.Subtle -> R.string.elevation_subtle
    FormaElevationStyle.Raised -> R.string.elevation_raised
}

@Composable
fun FormaPaletteStyle.label(): String = stringResource(labelRes())

@Composable
fun FormaColorMode.label(): String = stringResource(labelRes())

@Composable
fun FormaDensity.label(): String = stringResource(labelRes())

@Composable
fun FormaFrameStyle.label(): String = stringResource(labelRes())

@Composable
fun FormaElevationStyle.label(): String = stringResource(labelRes())

/** Display name of a preset key from [net.meekorah.forma.FormaPresets.all]; unknown keys are shown as they are. */
@Composable
fun presetLabel(key: String): String = when (key) {
    "Corporate" -> stringResource(R.string.preset_corporate)
    "Playful" -> stringResource(R.string.preset_playful)
    "Minimal" -> stringResource(R.string.preset_minimal)
    else -> key
}
