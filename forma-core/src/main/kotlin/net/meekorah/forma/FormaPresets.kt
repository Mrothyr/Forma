/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

/**
 * Built-in named presets — ready-made [FormaConfigSnapshot] instances
 * that showcase different design directions.
 */
object FormaPresets {

    /** Conservative, low-chroma look for business / enterprise UIs. */
    val Corporate = FormaConfigSnapshot(
        paletteStyle = FormaPaletteStyle.Neutral,
        density = FormaDensity.Standard,
        groupFrameStyle = FormaFrameStyle.Outlined,
        elevationStyle = FormaElevationStyle.Subtle,
        colorfulAvatars = false,
        cardRoundness = 12
    )

    /** Bold colors, generous spacing, rounded shapes. */
    val Playful = FormaConfigSnapshot(
        paletteStyle = FormaPaletteStyle.FruitSalad,
        density = FormaDensity.Comfortable,
        groupFrameStyle = FormaFrameStyle.Card,
        elevationStyle = FormaElevationStyle.Raised,
        colorfulAvatars = true,
        gradientAvatars = true,
        cardRoundness = 28
    )

    /** Monochrome, tight layout, no visual containers. */
    val Minimal = FormaConfigSnapshot(
        paletteStyle = FormaPaletteStyle.Monochrome,
        density = FormaDensity.Compact,
        groupFrameStyle = FormaFrameStyle.None,
        elevationStyle = FormaElevationStyle.Flat,
        colorfulAvatars = false,
        cardRoundness = 8
    )

    /** All built-in presets keyed by display name. */
    val all: Map<String, FormaConfigSnapshot> = mapOf(
        "Corporate" to Corporate,
        "Playful" to Playful,
        "Minimal" to Minimal
    )
}
