/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

/**
 * Canonical default values for every [FormaConfig] property.
 *
 * Used as the fallback configuration when no host-app config is provided
 * (e.g. `FormaTheme()` with no arguments). Also serves as the reference
 * implementation for new [FormaConfig] properties.
 */
object FormaDefaults : FormaConfig {
    override val colorMode = FormaColorMode.SYSTEM
    override val useDynamicColor = true
    override val paletteStyle = FormaPaletteStyle.TonalSpot
    override val customSeedColor: Int? = null
    override val amoledMode = false
    override val cardRoundness = 28
    override val avatarShapeId = 0
    override val callScreenAvatarShapeId = 20
    override val useSystemFont = true
    override val fontFamilyId = FormaFontFamilyIds.SANS_SERIF
    override val fontScale = 1.0f
    @Suppress("DEPRECATION")
    override val showCards = true
    @Suppress("DEPRECATION")
    override val showDividers = true
    override val uiBlur = false
    override val groupFrameStyle = FormaFrameStyle.Card
    override val density = FormaDensity.Standard
    override val elevationStyle = FormaElevationStyle.Flat
    override val inputStyle = FormaInputStyle.Filled
    override val showContactPicture = true
    override val showFirstLetter = true
    override val colorfulAvatars = true
    override val gradientAvatars = false
    override val navBarStyle = 0
    override val iconOnlyNav = false
    override val flipBottomNav = false
}

/**
 * String constants identifying the available font families.
 *
 * Pass one of these IDs as [FormaConfig.fontFamilyId] to select a
 * typeface. The resolution from ID to [FontFamily][androidx.compose.ui.text.font.FontFamily]
 * happens in `formaFontFamilyFromId()`.
 */
object FormaFontFamilyIds {
    const val SANS_SERIF = "sans_serif"
    const val ROBOTO = "roboto"
    const val UBUNTU = "ubuntu"
    const val SAMSUNG_ONE = "samsung_one"
    const val INTER = "inter"
    const val POPPINS = "poppins"
    const val SERIF = "serif"
    const val MONOSPACE = "monospace"
    const val CURSIVE = "cursive"
    const val CASUAL = "casual"
    const val CONDENSED = "sans_serif_condensed"
    const val LIGHT = "sans_serif_light"
    const val MEDIUM = "sans_serif_medium"
    const val BLACK = "sans_serif_black"
}
