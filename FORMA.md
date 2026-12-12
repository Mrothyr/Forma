# Forma Design System

Forma is a cross-app design system for Android. The core idea: **one shared
theme config controls the look & feel of every Forma-based app on a device.**
Users set their preferences once — palette, density, shapes, typography — and
all apps follow. No per-app theming, no visual fragmentation.

Built on Jetpack Compose and Material 3 Expressive. Everything is driven by
`FormaConfig` — an interface that apps implement today from local preferences,
and that will eventually be backed by a shared system service.

**License:** BSD-3-Clause (see [LICENSE](LICENSE))

---

## Vision

```
User preferences (shared)
        │
        ▼
  FormaThemeProvider          ← Android service / ContentProvider
        │
        ├──▶ App A (Dialer)   ← FormaTheme(config)
        ├──▶ App B (Messages) ← FormaTheme(config)
        └──▶ App C (Files)    ← FormaTheme(config)

One config → consistent look across all apps on the device.
```

The Forma Settings app (Sample) hosts the `FormaThemeProvider`. All Forma apps
query it via `rememberSharedFormaConfig()` and fall back to `FormaDefaults`
when the provider is not installed.

---

## Phases

### Phase 1 — Theme Foundation (complete)

Basic theming infrastructure. Colors, typography, shapes, motion — the visual
backbone every app needs.

| Area | What it provides |
|------|-----------------|
| **Color** | Seed-based palette generation via CIELab/LCH, 13 palette styles, light/dark/dynamic/AMOLED, call-specific semantic colors |
| **Typography** | 32 Material 3 text styles (16 base + 16 emphasized), 14 font families, global font scale |
| **Shape** | Corner radius scaling (5–48 dp), 36 expressive avatar shapes (Material Shapes), morph animation between any two shapes |
| **Motion** | 16 duration tokens, 7 easing curves, composable + static animation specs for spatial/effects/screen transitions |
| **Theme** | `FormaTheme` composable wrapping `MaterialExpressiveTheme`, 9 composition locals for injecting design tokens |

### Phase 2 — Semantic Layout (complete)

Higher-level abstractions that make layout decisions based on user preferences
rather than hardcoded values.

| Area | What it provides |
|------|-----------------|
| **Frame styles** | `Card` / `Outlined` / `Divider` / `None` — one setting changes every grouped container in the app |
| **Density** | `Compact` / `Standard` / `Comfortable` — drives all padding, gaps, min-heights via `FormaSpacing` |
| **Elevation** | `Flat` / `Subtle` / `Raised` — global shadow strategy |
| **Input style** | `Filled` / `Outlined` — text field appearance |
| **Components** | 20 composable files: avatar, dialogs, list items, switches, chips, sliders, buttons, navigation bar, overlay, swipe actions, reorderable grids, top bars, FABs, loading states, empty states |
| **Screen templates** | `FormaListScreen`, `FormaDetailScreen` — Scaffold + TopBar + Content patterns with spacing driven by density |

### Phase 3 — Publish-Ready Framework (complete)

Make Forma consumable as a standalone Maven artifact, independent of Kallisto.

| Goal | Status | Description |
|------|--------|-------------|
| **Config serialization** | done | `kotlinx.serialization` in forma-core: `@Serializable` enums + `FormaConfigSnapshot` data class implementing `FormaConfig`. Enables JSON presets, ContentProvider transport (Phase 5), platform-independent config exchange |
| **Maven Publish** | done | `maven-publish` plugin in each module, publish to GitHub Packages or Maven Central as `net.meekorah.forma:forma-core`, `forma-theme`, etc. |
| **Sample app** | done | Standalone sample app demonstrating all components with live config switching |
| **API documentation** | done | KDoc on all public APIs, Dokka 2.0 plugin configured (`./gradlew dokkaGenerate`) |
| **Version contract** | done | Semver for Forma modules, independent of Kallisto app version |
| **Theme presets** | done | Built-in named presets (e.g. "Corporate", "Playful", "Minimal") that set multiple config values at once — backed by `FormaConfigSnapshot` JSON files |
| **Snapshot testing** | done | Roborazzi screenshot tests for components across frame styles × densities × color modes (`./gradlew :core:forma-components:verifyRoborazziDebug`) |

### Phase 4 — Adaptive & Multi-Platform (future)

| Goal | Description |
|------|-------------|
| **Window size classes** | Responsive layouts (compact/medium/expanded) derived from `FormaConfig` |
| **Tablet/foldable** | Two-pane list-detail, navigation rail variants |
| **Compose Multiplatform** | Extract platform-agnostic code (forma-core already pure Kotlin), investigate Desktop/iOS targets |
| **Accessibility audit** | Formal WCAG compliance pass across all components |

### Phase 5 — Shared Theme Provider (complete)

The defining feature: a single theme config shared across all Forma apps on a
device. Users set preferences once, every app follows.

| Goal | Status | Description |
|------|--------|-------------|
| **Config externalization** | done | `FormaConfigSnapshot` serializable as JSON via `toJson()`/`fromJson()` — theme definition independent of app code |
| **FormaThemeProvider** | done | `ContentProvider` in `:core:forma-provider` serves active theme config; any Forma app queries it instead of local `SharedPreferences` |
| **Cross-app consistency** | done | Palette, density, shapes, typography, frame style — all shared. Install a new Forma app, it looks like your other apps out of the box |
| **Runtime switching** | done | `ContentObserver` pushes config changes live to all connected `FormaTheme` instances via `rememberSharedFormaConfig()` — no activity restart |
| **Fallback** | done | No provider installed? App falls back to local config or `FormaDefaults`. Zero hard dependencies |
| **Theme presets** | done | Users import/export theme configs as JSON; community-created presets shareable |
| **MVI event model** | done | `ThemeEvent` sealed interface + pure `reduceThemeEvent()` reducer in sample app — unidirectional data flow |
| **Settings app** | done | Sample app hosts the provider + exposes the preference UI |

### Phase 6 — App Blueprints (vision)

Reusable app-level flows as composable building blocks. Forma shifts from
design system to app framework at this boundary.

| Goal | Description |
|------|-------------|
| **Screen flows** | Pre-built flows: `FormaSettingsFlow` (complete settings UI from config), `FormaOnboardingFlow` (permissions + welcome), `FormaContactListFlow` (list + detail + edit) |
| **Domain modules** | `forma-contacts` (contact list patterns), `forma-communication` (call UI patterns) — optional modules apps can pull in |
| **Navigation integration** | Built-in navigation graphs for flows, pluggable into host app's nav structure |
| **Flow customization** | Slot-based API: host app injects custom sections into pre-built flows without forking |

---

## Module Structure

```
:core:forma-core          Pure Kotlin — no Compose dependency
:core:forma-theme         Compose + M3 — theme, colors, shapes, typography, motion
:core:forma-components    Compose + M3 + Coil — UI components
:core:forma-screens       Compose + M3 — screen templates
:core:forma-provider      Compose + Lifecycle — ContentProvider for cross-app theme sharing

Dependency chain:  core ← theme ← components ← screens
                              ↑
                           provider (depends on core + theme)
```

Apps depend on the highest module they need. Transitive `api` deps
expose everything below.

## Configuration

Apps use `rememberSharedFormaConfig()` to receive the shared theme from the
Forma Settings provider, falling back to `FormaDefaults`:

```kotlin
@Composable
fun MyAppTheme(content: @Composable () -> Unit) {
    val config = rememberSharedFormaConfig()
    FormaTheme(config = config, content = content)
}
```

For apps that need a custom local fallback, implement `FormaConfig` and pass it:

```kotlin
val config = rememberSharedFormaConfig(fallback = myLocalConfig)
FormaTheme(config = config) { /* ... */ }
```

## Component Inventory

### forma-core

| Export | Type | Purpose |
|--------|------|---------|
| `FormaConfig` | Interface | Full design-system configuration contract |
| `FormaDefaults` | Object | Canonical default values |
| `FormaPaletteStyle` | Enum | 13 palette variants (TonalSpot, Expressive, Neutral, Vibrant, FruitSalad, Rainbow, Content, Fidelity, Monochrome, BigClock, Candy, DeepOcean, SunsetGlow) |
| `FormaColorMode` | Enum | SYSTEM, LIGHT, DARK |
| `FormaFrameStyle` | Enum | Card, Outlined, Divider, None |
| `FormaDensity` | Enum | Compact, Standard, Comfortable |
| `FormaElevationStyle` | Enum | Flat, Subtle, Raised |
| `FormaInputStyle` | Enum | Filled, Outlined |
| `FormaFontFamilyIds` | Object | 14 font family ID constants |

### forma-theme

| Export | Type | Purpose |
|--------|------|---------|
| `FormaTheme` | @Composable | Master theme composable |
| `FormaAvatarStyle` | Data class | Avatar appearance rules |
| `FormaSurfaceStyle` | Data class | Legacy surface style (deprecated) |
| `FormaSpacing` | Object | Density-driven spacing values |
| `formaColorSchemeFromSeed()` | Function | CIELab/LCH palette generation |
| `FormaCallColors` | Data class | Answer/decline/hold semantic colors |
| `formaShapes()` | Function | Roundness-scaled Material shapes |
| `FormaMaterialShapes` | Object | 36 expressive avatar polygons |
| `formaAvatarShape()` | @Composable | Shape lookup by index (0–35) |
| `rememberFormaMorphShape()` | @Composable | Animated shape morphing |
| `formaTypography()` | Function | Scaled Material typography |
| `FormaMotion` | Object | Composable animation specs |
| `FormaStaticMotion` | Object | Non-composable animation specs |
| 10 CompositionLocals | — | Theme value injection (incl. `LocalFormaOverlayMode`) |

### forma-components

| Component | Purpose |
|-----------|---------|
| `FormaAvatar` | Contact avatar with photo, initials, colorful tinting, gradient, morph-on-press |
| `FormaListItem` | Rich list item with headline, supporting text, avatar/icon, trailing content |
| `FormaSectionHeader` | Section header with optional icon |
| `FormaSwitchListItem` | List item with trailing switch |
| `FormaSelectListItem` | List item that opens selection dialog |
| `FormaSliderListItem` | List item with inline slider |
| `FormaExpressiveGroup` | Grouped container respecting frame style |
| `FormaFrame` | Semantic surface wrapper (card/outlined/divider/none) |
| `FormaDialog` | Modal dialog with animated entry/exit and blur backdrop |
| `FormaConfirmationDialog` | Confirmation template |
| `FormaSelectionDialog` | Selection list template |
| `FormaBottomSheet` | Modal bottom sheet |
| `FormaDropdownMenu` | Dropdown menu |
| `FormaSwitch` | Material switch with checkmark |
| `FormaFilterChip` | Filter chip with morph animation (string-label and composable-label overloads) |
| `FormaToggleButton` | Toggle with shape animation |
| `FormaSegmentedOptionRow` | Segmented button row |
| `FormaExpressiveButton` | Rounded button with press morph |
| `FormaColorSwatchRow` | Horizontal color swatch selector |
| `FormaPreviewTile` | Preview tile for settings |
| `FormaTextField` | Text field respecting input style (filled/outlined) with Forma-scaled corners |
| `FormaTextFieldListItem` | List item with inline text field |
| `FormaActionButton` | Action button with four emphasis styles (Filled/Tonal/Outlined/Text), destructive variant, overlay-aware |
| `FormaTonalIconButton` | Tonal icon button with Forma-scaled corners, overlay-aware styling |
| `FormaImmersiveOverlay` | Full-screen overlay container — sets `LocalFormaOverlayMode`, nested components auto-adapt |
| `FormaDivider` | Horizontal divider with frame-style-aware visibility |
| `FormaNavigationBar` | Bottom navigation bar with semantic M3 colors |
| `FormaNavigationBarItem` | Navigation bar item with pre-configured indicator colors |
| `FormaMenuTopAppBar` | Top app bar with back button |
| `FormaFloatingActionButton` | FAB with optional blur |
| `FormaScrollToTopButton` | Animated scroll-to-top |
| `FormaSwipeToActionBox` | Swipe-to-action container |
| `FormaAlphabetSideBar` | A–Z fast scroll sidebar |
| `FormaReorderableGrid` | Drag-to-reorder grid/list |
| `FormaWavySlider` | Canvas-based wavy slider |
| `FormaEmptyState` | Empty/error placeholder |
| `FormaLoadingIndicator` | Loading spinners and pull-to-refresh |

### forma-screens

| Template | Purpose |
|----------|---------|
| `FormaListScreen` | Scaffold + TopBar + LazyColumn + FAB + scroll-to-top |
| `FormaDetailScreen` | Scaffold + TopBar + sectioned LazyColumn |

## Design Principles

1. **Semantic over prescriptive** — one config value changes every surface in the app
2. **Animation-native** — shape morphing, color transitions, motion specs integrated throughout
3. **Color harmony** — CIELab/LCH ensures vibrant, coherent palettes from any seed color
4. **Customization at scale** — 13 palettes × 36 shapes × 4 frames × 3 densities = thousands of permutations from one config
5. **Pure-Kotlin core** — forma-core has zero Compose dependency; usable in non-UI contexts
6. **Backward compatible** — deprecated typealiases bridge import path changes across versions
