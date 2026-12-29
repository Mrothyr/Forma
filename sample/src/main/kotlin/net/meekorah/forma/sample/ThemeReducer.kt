/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.fromJson

fun reduceThemeEvent(
    current: FormaConfigSnapshot,
    event: ThemeEvent
): FormaConfigSnapshot = when (event) {
    is ThemeEvent.SelectPreset -> FormaPresets.all[event.name] ?: current
    is ThemeEvent.SetPaletteStyle -> current.copy(paletteStyle = event.style)
    is ThemeEvent.SetColorMode -> current.copy(colorMode = event.mode)
    is ThemeEvent.SetDynamicColor -> current.copy(useDynamicColor = event.enabled)
    is ThemeEvent.SetAmoledMode -> current.copy(amoledMode = event.enabled)
    is ThemeEvent.SetDensity -> current.copy(density = event.density)
    is ThemeEvent.SetFrameStyle -> current.copy(groupFrameStyle = event.style)
    is ThemeEvent.SetElevationStyle -> current.copy(elevationStyle = event.style)
    is ThemeEvent.SetCardRoundness -> current.copy(cardRoundness = event.dp)
    is ThemeEvent.SetColorfulAvatars -> current.copy(colorfulAvatars = event.enabled)
    is ThemeEvent.SetGradientAvatars -> current.copy(gradientAvatars = event.enabled)
    is ThemeEvent.ImportJson -> FormaConfigSnapshot.fromJson(event.json)
}
