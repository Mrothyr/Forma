/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Immutable, serializable snapshot of all [FormaConfig] properties.
 *
 * Use [FormaConfig.toSnapshot] to capture a live config, or construct
 * directly for presets and JSON transport.
 */
@Serializable
data class FormaConfigSnapshot(
    override val colorMode: FormaColorMode = FormaDefaults.colorMode,
    override val useDynamicColor: Boolean = FormaDefaults.useDynamicColor,
    override val paletteStyle: FormaPaletteStyle = FormaDefaults.paletteStyle,
    override val customSeedColor: Int? = FormaDefaults.customSeedColor,
    override val amoledMode: Boolean = FormaDefaults.amoledMode,
    override val cardRoundness: Int = FormaDefaults.cardRoundness,
    override val avatarShapeId: Int = FormaDefaults.avatarShapeId,
    override val callScreenAvatarShapeId: Int = FormaDefaults.callScreenAvatarShapeId,
    override val useSystemFont: Boolean = FormaDefaults.useSystemFont,
    override val fontFamilyId: String = FormaDefaults.fontFamilyId,
    override val fontScale: Float = FormaDefaults.fontScale,
    @Suppress("DEPRECATION")
    override val showCards: Boolean = FormaDefaults.showCards,
    @Suppress("DEPRECATION")
    override val showDividers: Boolean = FormaDefaults.showDividers,
    override val uiBlur: Boolean = FormaDefaults.uiBlur,
    override val groupFrameStyle: FormaFrameStyle = FormaDefaults.groupFrameStyle,
    override val density: FormaDensity = FormaDefaults.density,
    override val elevationStyle: FormaElevationStyle = FormaDefaults.elevationStyle,
    override val inputStyle: FormaInputStyle = FormaDefaults.inputStyle,
    override val showContactPicture: Boolean = FormaDefaults.showContactPicture,
    override val showFirstLetter: Boolean = FormaDefaults.showFirstLetter,
    override val colorfulAvatars: Boolean = FormaDefaults.colorfulAvatars,
    override val gradientAvatars: Boolean = FormaDefaults.gradientAvatars,
    override val navBarStyle: Int = FormaDefaults.navBarStyle,
    override val iconOnlyNav: Boolean = FormaDefaults.iconOnlyNav,
    override val flipBottomNav: Boolean = FormaDefaults.flipBottomNav
) : FormaConfig {
    companion object
}

/** Capture a frozen snapshot of this config's current values. */
@Suppress("DEPRECATION")
fun FormaConfig.toSnapshot(): FormaConfigSnapshot =
    if (this is FormaConfigSnapshot) this
    else FormaConfigSnapshot(
        colorMode = colorMode,
        useDynamicColor = useDynamicColor,
        paletteStyle = paletteStyle,
        customSeedColor = customSeedColor,
        amoledMode = amoledMode,
        cardRoundness = cardRoundness,
        avatarShapeId = avatarShapeId,
        callScreenAvatarShapeId = callScreenAvatarShapeId,
        useSystemFont = useSystemFont,
        fontFamilyId = fontFamilyId,
        fontScale = fontScale,
        showCards = showCards,
        showDividers = showDividers,
        uiBlur = uiBlur,
        groupFrameStyle = groupFrameStyle,
        density = density,
        elevationStyle = elevationStyle,
        inputStyle = inputStyle,
        showContactPicture = showContactPicture,
        showFirstLetter = showFirstLetter,
        colorfulAvatars = colorfulAvatars,
        gradientAvatars = gradientAvatars,
        navBarStyle = navBarStyle,
        iconOnlyNav = iconOnlyNav,
        flipBottomNav = flipBottomNav
    )

private val formaJson = Json {
    prettyPrint = true
    encodeDefaults = false
    // Configs travel between apps built against different Forma versions.
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/** Serialize this snapshot to a JSON string. */
fun FormaConfigSnapshot.toJson(): String = formaJson.encodeToString(this)

/** Deserialize a [FormaConfigSnapshot] from a JSON string. */
fun FormaConfigSnapshot.Companion.fromJson(json: String): FormaConfigSnapshot =
    formaJson.decodeFromString(json)
