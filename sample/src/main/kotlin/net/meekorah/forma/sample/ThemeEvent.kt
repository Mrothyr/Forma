/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import net.meekorah.forma.FormaColorMode
import net.meekorah.forma.FormaDensity
import net.meekorah.forma.FormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.FormaPaletteStyle

sealed interface ThemeEvent {
    // Presets
    data class SelectPreset(val name: String) : ThemeEvent

    // Color
    data class SetPaletteStyle(val style: FormaPaletteStyle) : ThemeEvent
    data class SetColorMode(val mode: FormaColorMode) : ThemeEvent
    data class SetDynamicColor(val enabled: Boolean) : ThemeEvent
    data class SetAmoledMode(val enabled: Boolean) : ThemeEvent

    // Layout
    data class SetDensity(val density: FormaDensity) : ThemeEvent
    data class SetFrameStyle(val style: FormaFrameStyle) : ThemeEvent
    data class SetElevationStyle(val style: FormaElevationStyle) : ThemeEvent
    data class SetCardRoundness(val dp: Int) : ThemeEvent

    // Avatar
    data class SetColorfulAvatars(val enabled: Boolean) : ThemeEvent
    data class SetGradientAvatars(val enabled: Boolean) : ThemeEvent

    // JSON
    data class ImportJson(val json: String) : ThemeEvent
}
