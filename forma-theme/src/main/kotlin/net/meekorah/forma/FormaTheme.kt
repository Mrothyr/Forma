/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import net.meekorah.forma.color.FormaDarkColorScheme
import net.meekorah.forma.color.FormaLightColorScheme
import net.meekorah.forma.color.formaCallColors
import net.meekorah.forma.color.formaColorSchemeFromSeed
import net.meekorah.forma.color.toAmoledColorScheme
import net.meekorah.forma.color.toFormaColors
import net.meekorah.forma.shape.formaAvatarShape
import net.meekorah.forma.shape.formaShapes
import net.meekorah.forma.shape.toFormaShapeSet
import net.meekorah.forma.typography.formaFontFamilyFromId
import net.meekorah.forma.typography.formaTypography
import net.meekorah.forma.typography.toFormaTextStyles

/**
 * Sentinel value indicating no custom primary seed color has been set.
 * It collides with opaque white (`0xFFFFFFFF`); [FormaConfig.customSeedColor] is nullable instead.
 */
@Deprecated("Use FormaConfig.customSeedColor == null instead.")
const val CUSTOM_PRIMARY_COLOR_UNSET: Int = -1

/**
 * Root composable that applies the Forma design system to [content].
 *
 * Wraps [MaterialExpressiveTheme] and sets up all Forma composition locals
 * (color, shape, typography, motion, avatar style, frame style, density, etc.)
 * based on the supplied [config].
 *
 * @param config Design-system configuration; defaults to [FormaDefaults].
 * @param darkThemeOverride Forces light/dark regardless of [FormaConfig.colorMode]. `null` = respect config.
 * @param content App content that will inherit Forma theming.
 */
@Composable
fun FormaTheme(
    config: FormaConfig = FormaDefaults,
    darkThemeOverride: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val darkTheme = darkThemeOverride ?: when (config.colorMode) {
        FormaColorMode.LIGHT -> false
        FormaColorMode.DARK -> true
        FormaColorMode.SYSTEM -> systemDark
    }

    val customSeedColor = config.customSeedColor
    val paletteStyle = config.paletteStyle

    val colorScheme = remember(config.useDynamicColor, config.amoledMode, customSeedColor, darkTheme, paletteStyle) {
        val base = when {
            customSeedColor != null ->
                formaColorSchemeFromSeed(customSeedColor, darkTheme, paletteStyle)

            config.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val systemScheme = if (darkTheme) {
                    androidx.compose.material3.dynamicDarkColorScheme(context)
                } else {
                    androidx.compose.material3.dynamicLightColorScheme(context)
                }
                if (paletteStyle == FormaPaletteStyle.TonalSpot) {
                    systemScheme
                } else {
                    formaColorSchemeFromSeed(systemScheme.primary.toArgb(), darkTheme, paletteStyle)
                }
            }

            darkTheme -> FormaDarkColorScheme
            else -> FormaLightColorScheme
        }
        if (darkTheme && config.amoledMode) base.toAmoledColorScheme() else base
    }

    val cardRoundness = config.cardRoundness.coerceAtLeast(5)
    val shapes = remember(cardRoundness) { formaShapes(cardRoundness) }
    val callColors = remember(colorScheme, darkTheme) { formaCallColors(colorScheme, darkTheme) }

    val typography = remember(config.useSystemFont, config.fontFamilyId, config.fontScale) {
        val fontFamily = if (config.useSystemFont) {
            FontFamily.Default
        } else {
            formaFontFamilyFromId(config.fontFamilyId)
        }
        formaTypography(fontFamily, config.fontScale)
    }

    val avatarShape = formaAvatarShape(config.avatarShapeId)
    val avatarStyle = remember(
        config.showContactPicture, config.showFirstLetter,
        config.colorfulAvatars, config.gradientAvatars, avatarShape
    ) {
        FormaAvatarStyle(
            showPicture = config.showContactPicture,
            showFirstLetter = config.showFirstLetter,
            colorful = config.colorfulAvatars,
            gradient = config.gradientAvatars,
            shape = avatarShape
        )
    }

    @Suppress("DEPRECATION")
    val surfaceStyle = remember(config.showCards, config.showDividers) {
        FormaSurfaceStyle(showCards = config.showCards, showDividers = config.showDividers)
    }

    val formaColors = remember(colorScheme) { colorScheme.toFormaColors() }
    val formaTextStyles = remember(typography) { typography.toFormaTextStyles() }
    val formaShapeSet = remember(shapes) { shapes.toFormaShapeSet() }

    CompositionLocalProvider(
        LocalFormaColors provides formaColors,
        LocalFormaTextStyles provides formaTextStyles,
        LocalFormaShapeSet provides formaShapeSet,
        LocalCallColors provides callColors,
        LocalCardRoundness provides cardRoundness,
        LocalNavBarStyle provides config.navBarStyle,
        LocalFormaSurfaceStyle provides surfaceStyle,
        LocalFormaAvatarStyle provides avatarStyle,
        LocalFormaFrameStyle provides config.groupFrameStyle,
        LocalFormaDensity provides config.density,
        LocalFormaElevationStyle provides config.elevationStyle,
        LocalFormaInputStyle provides config.inputStyle
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = shapes,
            typography = typography,
            content = content
        )
    }
}
