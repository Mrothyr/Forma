/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.typography

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import net.meekorah.forma.FormaFontFamilyIds
import net.meekorah.forma.theme.R

private fun systemFontFamily(name: String): FontFamily =
    FontFamily(Typeface.create(name, Typeface.NORMAL))

/** System font names under which Samsung devices expose their One UI font, in order of preference. */
private val SamsungOneFontNames = listOf("samsung-one", "sec")

/** Texts whose rendered width differs between virtually any two typefaces. */
private val FontProbeTexts = listOf("Hamburgefonstiv 0123", "gjpqy WMiIl", "The quick brown fox")
private const val FontProbeTextSize = 100f

/**
 * Whether [typeface] renders text differently from the system default font.
 *
 * `Typeface.create` returns the default font for an unknown family name, but not necessarily the same instance as
 * [Typeface.DEFAULT], so comparing references is unreliable. Comparing measured text widths does not depend on that.
 */
private fun isDistinctFromDefault(typeface: Typeface): Boolean {
    val reference = Paint().apply { this.typeface = Typeface.DEFAULT; textSize = FontProbeTextSize }
    val candidate = Paint().apply { this.typeface = typeface; textSize = FontProbeTextSize }
    return FontProbeTexts.any { candidate.measureText(it) != reference.measureText(it) }
}

/**
 * The Samsung One UI system font, or [FontFamily.SansSerif] where the device has none. On a device whose default
 * font already is the Samsung font, both are identical, so the fallback looks the same.
 */
private fun samsungOneFontFamily(): FontFamily = try {
    SamsungOneFontNames
        .map { Typeface.create(it, Typeface.NORMAL) }
        .firstOrNull { isDistinctFromDefault(it) }
        ?.let { FontFamily(it) }
        ?: FontFamily.SansSerif
} catch (e: Exception) {
    FontFamily.SansSerif
}

/** Resolves a [FormaFontFamilyIds] string to a [FontFamily]. Falls back to [FontFamily.SansSerif]. */
fun formaFontFamilyFromId(id: String?): FontFamily = when (id) {
    FormaFontFamilyIds.SERIF -> FontFamily.Serif
    FormaFontFamilyIds.MONOSPACE -> FontFamily.Monospace
    FormaFontFamilyIds.CURSIVE -> FontFamily.Cursive
    FormaFontFamilyIds.CASUAL -> systemFontFamily("casual")
    FormaFontFamilyIds.CONDENSED -> systemFontFamily("sans-serif-condensed")
    FormaFontFamilyIds.LIGHT -> systemFontFamily("sans-serif-light")
    FormaFontFamilyIds.MEDIUM -> systemFontFamily("sans-serif-medium")
    FormaFontFamilyIds.BLACK -> systemFontFamily("sans-serif-black")
    FormaFontFamilyIds.ROBOTO -> systemFontFamily("roboto")
    FormaFontFamilyIds.UBUNTU -> FontFamily(Font(R.font.ubuntu_regular))
    FormaFontFamilyIds.SAMSUNG_ONE -> samsungOneFontFamily()
    FormaFontFamilyIds.INTER -> FontFamily(Font(R.font.inter_regular))
    FormaFontFamilyIds.POPPINS -> FontFamily(Font(R.font.poppins_regular))
    else -> FontFamily.SansSerif
}

private fun formaTextStyle(
    fontSize: Float,
    lineHeight: Float,
    letterSpacing: Float,
    fontWeight: FontWeight,
    fontFamily: FontFamily,
    scale: Float
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = (fontSize * scale).sp,
    lineHeight = (lineHeight * scale).sp,
    letterSpacing = letterSpacing.sp
)

/**
 * Builds a full Material 3 Expressive [Typography] with all standard and emphasized roles.
 *
 * @param fontFamily Typeface applied to every text style.
 * @param scale Multiplier applied to all font sizes and line heights, used for the
 *              text-size accessibility preference.
 */
fun formaTypography(
    fontFamily: FontFamily = FontFamily.Default,
    scale: Float = 1f
): Typography = Typography(
    displayLarge = formaTextStyle(57f, 64f, -0.2f, FontWeight.Normal, fontFamily, scale),
    displayMedium = formaTextStyle(45f, 52f, 0f, FontWeight.Normal, fontFamily, scale),
    displaySmall = formaTextStyle(36f, 44f, 0f, FontWeight.Normal, fontFamily, scale),
    headlineLarge = formaTextStyle(32f, 40f, 0f, FontWeight.Normal, fontFamily, scale),
    headlineMedium = formaTextStyle(28f, 36f, 0f, FontWeight.Normal, fontFamily, scale),
    headlineSmall = formaTextStyle(24f, 32f, 0f, FontWeight.Normal, fontFamily, scale),
    titleLarge = formaTextStyle(22f, 28f, 0f, FontWeight.Normal, fontFamily, scale),
    titleMedium = formaTextStyle(16f, 24f, 0.2f, FontWeight.Medium, fontFamily, scale),
    titleSmall = formaTextStyle(14f, 20f, 0.1f, FontWeight.Medium, fontFamily, scale),
    bodyLarge = formaTextStyle(16f, 24f, 0.5f, FontWeight.Normal, fontFamily, scale),
    bodyMedium = formaTextStyle(14f, 20f, 0.2f, FontWeight.Normal, fontFamily, scale),
    bodySmall = formaTextStyle(12f, 16f, 0.4f, FontWeight.Normal, fontFamily, scale),
    labelLarge = formaTextStyle(14f, 20f, 0.1f, FontWeight.Medium, fontFamily, scale),
    labelMedium = formaTextStyle(12f, 16f, 0.5f, FontWeight.Medium, fontFamily, scale),
    labelSmall = formaTextStyle(11f, 16f, 0.5f, FontWeight.Medium, fontFamily, scale),
    displayLargeEmphasized = formaTextStyle(57f, 64f, 0f, FontWeight.Medium, fontFamily, scale),
    displayMediumEmphasized = formaTextStyle(45f, 52f, 0f, FontWeight.Medium, fontFamily, scale),
    displaySmallEmphasized = formaTextStyle(36f, 44f, 0f, FontWeight.Medium, fontFamily, scale),
    headlineLargeEmphasized = formaTextStyle(32f, 40f, 0f, FontWeight.Medium, fontFamily, scale),
    headlineMediumEmphasized = formaTextStyle(28f, 36f, 0f, FontWeight.Medium, fontFamily, scale),
    headlineSmallEmphasized = formaTextStyle(24f, 32f, 0f, FontWeight.Medium, fontFamily, scale),
    titleLargeEmphasized = formaTextStyle(22f, 28f, 0f, FontWeight.Medium, fontFamily, scale),
    titleMediumEmphasized = formaTextStyle(16f, 24f, 0.15f, FontWeight.Bold, fontFamily, scale),
    titleSmallEmphasized = formaTextStyle(14f, 20f, 0.1f, FontWeight.Bold, fontFamily, scale),
    bodyLargeEmphasized = formaTextStyle(16f, 24f, 0.15f, FontWeight.Medium, fontFamily, scale),
    bodyMediumEmphasized = formaTextStyle(14f, 20f, 0.25f, FontWeight.Medium, fontFamily, scale),
    bodySmallEmphasized = formaTextStyle(12f, 16f, 0.4f, FontWeight.Medium, fontFamily, scale),
    labelLargeEmphasized = formaTextStyle(14f, 20f, 0.1f, FontWeight.Bold, fontFamily, scale),
    labelMediumEmphasized = formaTextStyle(12f, 16f, 0.5f, FontWeight.Bold, fontFamily, scale),
    labelSmallEmphasized = formaTextStyle(11f, 16f, 0.5f, FontWeight.Bold, fontFamily, scale)
)

/** Default typography instance using [FontFamily.Default] at 1× scale. */
val FormaTypography: Typography = formaTypography()
