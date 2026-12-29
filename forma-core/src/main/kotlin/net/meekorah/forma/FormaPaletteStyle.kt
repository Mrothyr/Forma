/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Palette variant that controls how primary, secondary, tertiary, and neutral
 * tonal palettes are derived from a seed color.
 *
 * Each entry carries a set of chroma/hue factors that the CIELab/LCH color
 * engine in [formaColorSchemeFromSeed][net.meekorah.forma.color.formaColorSchemeFromSeed]
 * uses to shift and scale the base seed hue and chroma. Entries with a non-null
 * [hueAnchor] pull the resolved hue toward a fixed point, weighted by
 * [hueAnchorWeight].
 *
 * @property id Stable string identifier used for serialization and preference storage.
 * @property primaryChromaFactor Multiplier applied to the seed chroma for the primary palette.
 * @property primaryHueShift Degrees added to the seed hue for the primary palette.
 * @property secondaryHueOffset Hue offset in degrees for the secondary palette relative to primary.
 * @property secondaryChromaFactor Chroma ratio of secondary to primary.
 * @property tertiaryHueOffset Hue offset in degrees for the tertiary palette relative to primary.
 * @property tertiaryChromaFactor Chroma ratio of tertiary to primary.
 * @property neutralChromaFactor Controls how much chroma bleeds into neutral surfaces.
 * @property hueAnchor Optional fixed hue that the resolved hue is pulled toward.
 * @property hueAnchorWeight Blend weight (0–1) between the seed hue and [hueAnchor].
 */
@Serializable
enum class FormaPaletteStyle(
    /** Stable string identifier for serialization and preferences. */
    @Transient val id: String = "",
    @Transient val primaryChromaFactor: Float = 0f,
    @Transient val primaryHueShift: Float = 0f,
    @Transient val secondaryHueOffset: Float = 0f,
    @Transient val secondaryChromaFactor: Float = 0f,
    @Transient val tertiaryHueOffset: Float = 0f,
    @Transient val tertiaryChromaFactor: Float = 0f,
    @Transient val neutralChromaFactor: Float = 0f,
    @Transient val hueAnchor: Float? = null,
    @Transient val hueAnchorWeight: Float = 0f
) {
    @SerialName("tonal_spot")
    TonalSpot("tonal_spot", 1.0f, 0f, 0f, 0.34f, 60f, 0.5f, 1.0f),
    @SerialName("expressive")
    Expressive("expressive", 1.4f, 0f, -25f, 0.65f, 95f, 0.75f, 1.15f),
    @SerialName("neutral")
    Neutral("neutral", 0.35f, 0f, 0f, 0.18f, 60f, 0.22f, 0.45f),
    @SerialName("vibrant")
    Vibrant("vibrant", 1.6f, 0f, 12f, 0.7f, 72f, 0.85f, 1.25f),
    @SerialName("fruit_salad")
    FruitSalad("fruit_salad", 1.45f, -18f, 95f, 0.95f, 205f, 0.85f, 1.15f),
    @SerialName("rainbow")
    Rainbow("rainbow", 1.35f, 0f, 120f, 0.95f, 240f, 0.95f, 1.05f),
    @SerialName("content")
    Content("content", 1.12f, 0f, 0f, 0.34f, 60f, 0.5f, 1.0f),
    @SerialName("fidelity")
    Fidelity("fidelity", 1.28f, 0f, 0f, 0.28f, 60f, 0.45f, 0.85f),
    @SerialName("monochrome")
    Monochrome("monochrome", 0f, 0f, 0f, 0f, 0f, 0f, 0f),
    @SerialName("big_clock")
    BigClock("big_clock", 1.5f, 0f, 0f, 0.45f, 90f, 0.55f, 1.35f, hueAnchor = 225f, hueAnchorWeight = 0.55f),
    @SerialName("candy")
    Candy("candy", 0.95f, 0f, 42f, 0.72f, 155f, 0.68f, 1.45f, hueAnchor = 330f, hueAnchorWeight = 0.35f),
    @SerialName("deep_ocean")
    DeepOcean("deep_ocean", 1.15f, 0f, 22f, 0.5f, 48f, 0.6f, 1.05f, hueAnchor = 225f, hueAnchorWeight = 0.7f),
    @SerialName("sunset_glow")
    SunsetGlow("sunset_glow", 1.25f, 0f, -38f, 0.65f, -78f, 0.7f, 1.2f, hueAnchor = 32f, hueAnchorWeight = 0.6f);

    /** Resolves the hue used for the primary palette from [seedHue] (anchor pull, then [primaryHueShift]); result in 0..360. */
    fun resolveHue(seedHue: Float): Float {
        val anchored = hueAnchor?.let { anchor ->
            val weight = hueAnchorWeight.coerceIn(0f, 1f)
            val delta = ((anchor - seedHue + 540f) % 360f) - 180f
            (seedHue + delta * weight + 360f) % 360f
        } ?: seedHue
        return (anchored + primaryHueShift + 360f) % 360f
    }
}

/** Looks up a [FormaPaletteStyle] by its [FormaPaletteStyle.id], falling back to [FormaPaletteStyle.TonalSpot]. */
fun formaPaletteStyleFromId(id: String?): FormaPaletteStyle =
    FormaPaletteStyle.entries.firstOrNull { it.id == id } ?: FormaPaletteStyle.TonalSpot
