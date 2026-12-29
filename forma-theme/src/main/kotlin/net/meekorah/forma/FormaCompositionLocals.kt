/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import net.meekorah.forma.color.FormaCallColors
import net.meekorah.forma.color.FormaColors
import net.meekorah.forma.color.toFormaColors
import net.meekorah.forma.color.formaCallColors
import net.meekorah.forma.color.FormaLightColorScheme
import net.meekorah.forma.shape.FormaShapeDefaults
import net.meekorah.forma.shape.FormaShapeSet
import net.meekorah.forma.shape.formaShapes
import net.meekorah.forma.shape.toFormaShapeSet
import net.meekorah.forma.typography.FormaTextStyles
import net.meekorah.forma.typography.FormaTypography
import net.meekorah.forma.typography.toFormaTextStyles

/** Color roles of the current theme; read via `FormaDesign.colors`. Defaults to the light fallback scheme. */
val LocalFormaColors: ProvidableCompositionLocal<FormaColors> =
    staticCompositionLocalOf { FormaLightColorScheme.toFormaColors() }

/** Text styles of the current theme; read via `FormaDesign.textStyles`. */
val LocalFormaTextStyles: ProvidableCompositionLocal<FormaTextStyles> =
    staticCompositionLocalOf { FormaTypography.toFormaTextStyles() }

/** Shape scale of the current theme; read via `FormaDesign.shapeSet`. */
val LocalFormaShapeSet: ProvidableCompositionLocal<FormaShapeSet> =
    staticCompositionLocalOf { formaShapes().toFormaShapeSet() }

/** Card corner radius in dp. Default: [FormaShapeDefaults.DefaultRoundness]. */
val LocalCardRoundness: ProvidableCompositionLocal<Int> =
    staticCompositionLocalOf { FormaShapeDefaults.DefaultRoundness }

/** Semantic colors for call-screen answer/decline/hold buttons. */
val LocalCallColors: ProvidableCompositionLocal<FormaCallColors> =
    staticCompositionLocalOf { formaCallColors(FormaLightColorScheme, darkTheme = false) }

/** Bottom navigation visual style index. Default: `0` (standard). */
val LocalNavBarStyle: ProvidableCompositionLocal<Int> =
    staticCompositionLocalOf { 0 }

/** Legacy surface style. `null` when no [FormaTheme] is in scope. */
val LocalFormaSurfaceStyle: ProvidableCompositionLocal<FormaSurfaceStyle?> =
    staticCompositionLocalOf { null }

/** Avatar appearance rules. `null` when no [FormaTheme] is in scope. */
val LocalFormaAvatarStyle: ProvidableCompositionLocal<FormaAvatarStyle?> =
    staticCompositionLocalOf { null }

// ── Semantic Layout (Phase 2) ───────────────────────────────────────────

/** How grouped containers render (Card / Outlined / Divider / None). Default: [FormaFrameStyle.Card]. */
val LocalFormaFrameStyle = compositionLocalOf { FormaFrameStyle.Card }

/** Global spacing density. Default: [FormaDensity.Standard]. */
val LocalFormaDensity = compositionLocalOf { FormaDensity.Standard }

/** Shadow strategy for card surfaces. Default: [FormaElevationStyle.Flat]. */
val LocalFormaElevationStyle = compositionLocalOf { FormaElevationStyle.Flat }

/** Text input field visual style. Default: [FormaInputStyle.Filled]. */
val LocalFormaInputStyle = compositionLocalOf { FormaInputStyle.Filled }

/** When `true`, components are inside an immersive overlay (dark background, photo viewer, etc.).
 *  Buttons adapt to semi-transparent styling automatically. Default: `false`. */
val LocalFormaOverlayMode = compositionLocalOf { false }
