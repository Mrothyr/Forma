/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

/**
 * Contract for all Forma design-system configuration.
 *
 * A host application implements this interface to feed its persisted user
 * preferences into [FormaTheme]. The design system itself never reads
 * storage directly — it receives everything through this config.
 *
 * See [FormaDefaults] for the canonical default values.
 */
interface FormaConfig {

    // ── Color ────────────────────────────────────────────────────────────

    /** Light / dark / system-follow color mode. */
    val colorMode: FormaColorMode

    /** Whether to derive the color scheme from the device wallpaper (Android 12+). */
    val useDynamicColor: Boolean

    /** Material palette variant used when generating the color scheme from a seed. */
    val paletteStyle: FormaPaletteStyle

    /**
     * Optional ARGB seed color that overrides the wallpaper-derived seed.
     * `null` means "use the system dynamic color seed".
     */
    val customSeedColor: Int?

    /** Pure-black background in dark mode for AMOLED displays. */
    val amoledMode: Boolean

    // ── Shape ────────────────────────────────────────────────────────────

    /**
     * Corner radius in dp applied to card surfaces.
     * Values below 5 are raised to 5 by the theme, and the shape scale is capped at 48.
     * The shared theme provider accepts 5–32; the in-app picker offers 5, 12, 20, 28 and 32.
     */
    val cardRoundness: Int

    /**
     * Index into [formaAvatarShape] (0–35). Controls the geometric shape
     * used for contact avatars in lists and detail screens.
     * Out-of-range values fall back to `MaterialTheme.shapes.large`.
     */
    val avatarShapeId: Int

    /**
     * Same semantics as [avatarShapeId] but applied specifically to the
     * full-screen call UI avatar. Separated so users can keep a bolder
     * shape on the call screen without affecting list avatars.
     */
    val callScreenAvatarShapeId: Int

    // ── Typography ───────────────────────────────────────────────────────

    /**
     * When `true`, the system default typeface is used and [fontFamilyId]
     * is ignored.
     */
    val useSystemFont: Boolean

    /**
     * Identifier selecting the font family.
     * Must match one of the constants in [FormaFontFamilyIds]
     * (e.g. `"sans_serif"`, `"ubuntu"`, `"inter"`).
     * Only effective when [useSystemFont] is `false`.
     */
    val fontFamilyId: String

    /**
     * Global text-size multiplier applied on top of the system font scale.
     * `1.0` = no extra scaling. Reasonable range: 0.8–1.3.
     */
    val fontScale: Float

    // ── Surface ──────────────────────────────────────────────────────────

    /** Show card surfaces behind list items. */
    @Deprecated(
        "Use groupFrameStyle instead. Card→showCards=true, Divider→showDividers=true.",
        replaceWith = ReplaceWith("groupFrameStyle")
    )
    val showCards: Boolean

    /** Show thin dividers between list items. */
    @Deprecated(
        "Use groupFrameStyle instead. Card→showCards=true, Divider→showDividers=true.",
        replaceWith = ReplaceWith("groupFrameStyle")
    )
    val showDividers: Boolean

    /** Enable blurred-glass backdrop effects on dialogs and overlays. */
    val uiBlur: Boolean

    // ── Semantic Layout (Phase 2) ───────────────────────────────────────

    /** How grouped item containers render: Card, Outlined, Divider, None. */
    val groupFrameStyle: FormaFrameStyle

    /** Global spacing density affecting padding, gaps, min heights. */
    val density: FormaDensity

    /** Shadow strategy for card surfaces. */
    val elevationStyle: FormaElevationStyle

    /** Text input field visual style. */
    val inputStyle: FormaInputStyle

    // ── Avatar display ───────────────────────────────────────────────────

    /** Show the contact photo in list rows and detail headers. */
    val showContactPicture: Boolean

    /** Show the first letter of the contact name when no photo is available. */
    val showFirstLetter: Boolean

    /** Tint placeholder avatars with per-contact hue-shifted colors. */
    val colorfulAvatars: Boolean

    /** Apply a vertical gradient to placeholder avatars (requires [colorfulAvatars]). */
    val gradientAvatars: Boolean

    // ── Navigation ───────────────────────────────────────────────────────

    /**
     * Bottom navigation visual style.
     * `0` = standard Material bottom-nav bar, `1` = compact toolbar style.
     */
    val navBarStyle: Int

    /** Hide labels on bottom-nav items; show icons only. */
    val iconOnlyNav: Boolean

    /** Mirror bottom-nav item order (right-to-left). */
    val flipBottomNav: Boolean
}
