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
| **Theme** | `FormaTheme` composable wrapping `MaterialExpressiveTheme`, 10 composition locals for injecting design tokens |

### Phase 2 — Semantic Layout (complete)

Higher-level abstractions that make layout decisions based on user preferences
rather than hardcoded values.

| Area | What it provides |
|------|-----------------|
| **Frame styles** | `Card` / `Outlined` / `Divider` / `None` — one setting changes every grouped container in the app |
| **Density** | `Compact` / `Standard` / `Comfortable` — drives list item padding, gaps, min height and avatar size, group/card header spacing, empty-state padding, action buttons (height and padding), icon-tile buttons, dialogs (padding, action height and gaps) and the spacing of the screen templates via `FormaSpacing`. Text fields, chips, icon buttons and the navigation bars keep the fixed Material sizes |
| **Elevation** | `Flat` / `Subtle` / `Raised` — global shadow strategy |
| **Input style** | `Filled` / `Outlined` — text field appearance |
| **Components** | 31 source files: avatar, dialogs, list items, switches, chips, sliders, buttons, navigation bar, overlay, swipe actions, reorderable lists, top bars, FABs, loading states, empty states |
| **Screen templates** | `FormaListScreen`, `FormaDetailScreen` — Scaffold + TopBar + Content patterns with spacing driven by density |

### Phase 3 — Publish-Ready Framework (complete)

Make Forma consumable as a standalone Maven artifact, independent of Kallisto.

| Goal | Status | Description |
|------|--------|-------------|
| **Config serialization** | done | `kotlinx.serialization` in forma-core: `@Serializable` enums + `FormaConfigSnapshot` data class implementing `FormaConfig`. Enables JSON presets, ContentProvider transport (Phase 5), platform-independent config exchange |
| **Maven Publish** | done | `maven-publish` plugin in each module, publish to GitHub Packages or Maven Central as `net.meekorah.forma:forma-core`, `forma-theme`, etc. |
| **Sample app** | done | Standalone sample app demonstrating all components with live config switching |
| **API documentation** | done | KDoc on all public APIs, Dokka 2.0 plugin configured (`./gradlew dokkaGenerate`) |
| **Version contract** | done | Semver for Forma modules, independent of Kallisto app version. The version is maintained in one place only (`formaVersion` in `gradle.properties`); `FormaVersion`, the Maven publications and the sample app derive from it |
| **Theme presets** | done | Built-in named presets (e.g. "Corporate", "Playful", "Minimal") that set multiple config values at once — backed by `FormaConfigSnapshot` JSON files |
| **Snapshot testing** | done | Roborazzi screenshot tests for components across frame styles × densities × color modes (`./gradlew :forma-components:verifyRoborazziDebug`, 267 tests) plus JUnit logic tests for config, color math and avatar helpers (`:forma-core`, `:forma-theme`, `:forma-provider`, `:forma-components` `testDebugUnitTest`) and a smoke test that composes every tab and catalog section of the sample app (`:sample:testDebugUnitTest`) |

### Phase 4 — Adaptive & Multi-Platform (future)

| Goal | Description |
|------|-------------|
| **Window size classes** | Responsive layouts (compact/medium/expanded) derived from `FormaConfig` |
| **Tablet/foldable** | Two-pane list-detail, navigation rail variants |
| **Compose Multiplatform** | Extract platform-agnostic code (forma-core is already free of UI code), investigate Desktop/iOS targets |
| **Accessibility audit** | Formal WCAG compliance pass across all components |

### Phase 5 — Shared Theme Provider (complete)

The defining feature: a single theme config shared across all Forma apps on a
device. Users set preferences once, every app follows.

| Goal | Status | Description |
|------|--------|-------------|
| **Config externalization** | done | `FormaConfigSnapshot` serializable as JSON via `toJson()`/`fromJson()` — theme definition independent of app code |
| **FormaThemeProvider** | done | `ContentProvider` in `:forma-provider` serves active theme config; any Forma app queries it instead of local `SharedPreferences` |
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
| **UI definition layer** | Describe a UI once as a structure (app → screen → row → column → field) and drive it at runtime with state and events only; see the draft below |

#### Principle: structure and logic do not mix

The UI of an app is a predefined **structure**; the app's **logic** talks to it only through separate, typed
data (outputs it provides, inputs it receives). Logic never creates or arranges UI elements, and the structure
never fetches data or decides what currently applies. Example of the forbidden mixed form: "add a Forma text
output here because I need it right now and print the fitting text".

- **Outputs are semantic values, not display strings** (`Error.Network`, `count = 3`, `Status.Loaded`). The
  structure decides how a value is shown (text, icon, color, plural, language).
- **Enforced technically, not by convention:** the app side sees the definition and the input/output types, not
  the individual building blocks (an app cannot import what is not visible; compare
  `scripts/check-app-material-imports.sh` one level higher); the set of elements is closed, new requirements
  extend the definition and are not inlined in logic.
- **Status:** in the current code (1.x) apps may still compose the components directly; that is allowed and not
  checked. **For 2.0 the rule is hard and without exceptions:** no escape hatch to plain Compose in the UI layer.
  A special case needs a new element in the definition.

#### Draft: UI definition layer (`forma-ui`)

Today the structure of a screen lives in the app's Compose code, mixed with its data. Forma provides the
components and the theme, and the only data Forma owns is the shared config. The draft separates three parts:

| Part | Responsibility | Owner |
|------|----------------|-------|
| **Structure** | Which elements exist and how they nest (screen, list, row, column, field) | Forma (description and interpreter) |
| **State** | What is shown: texts, lists, `enabled`, errors, selection, loading | app logic |
| **Events** | What the user does: click, text input, swipe, selection | UI → app logic |

Data flows one way (`UI = f(state)`, events go up); the sample app's `ThemeEvent` / `reduceThemeEvent` /
`ThemeViewModel` already follow this. Bindings use typed keys instead of strings
(`FormaField<String>`, `FormaList<Contact>`); one-time effects (navigation, dialogs) use a separate channel.

Open design points: what stays local (cursor, scroll position, swipe) versus what becomes an event; list
changes as diffs with stable keys; validation and errors belong to the state. Special cases (swipe, reorder,
custom layouts) get their own element in the definition; there is deliberately no escape hatch (see principle). The first form is a typed Kotlin builder; a serialized
description (JSON, shareable between apps and via the provider) stays possible.

**Scope:** decided to be part of 2.0, with the rule hard from the start (it can be relaxed later, not tightened).
The module itself changes no existing signature; the breaking part is that app modules can no longer import the
individual components. **Order within 2.0:** *after* the signature redesign (parameter budget, slots, no
Material types), because the interpreter drives the components through their signatures. A throwaway
prototype of one screen (contact list with search, delete and confirmation dialog) can be built earlier to test
the cut between structure, state and events; it is not released.

---

## Module Structure

```
:forma-core               UI-free (Android library) — no Compose dependency
:forma-theme              Compose + M3 — theme, colors, shapes, typography, motion
:forma-components         Compose + M3 + Coil — UI components
:forma-screens            Compose + M3 — screen templates
:forma-provider           Compose + Lifecycle — ContentProvider for cross-app theme sharing

Dependency chain:  core ← theme ← components ← screens
                              ↑
                           provider (depends on core)
```

Apps depend on the highest module they need. Transitive `api` deps
expose everything below.

## Localization and versioning

- **Strings:** default texts of components (back, close, confirm, cancel, OK, selected, select option,
  select number, scroll to top) come from `forma-components/src/main/res/values/strings.xml`, with a
  German translation in `values-de`. The component signatures keep `String` parameters, so apps can still
  pass their own text.
- **Version:** `formaVersion` in `gradle.properties` is the single source. `FormaVersion.MAJOR/MINOR/PATCH`
  are generated from it into `BuildConfig` of `forma-core`.
- **Changes:** user-relevant changes are recorded in [CHANGELOG.md](CHANGELOG.md) under `[Unreleased]`.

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
| `FormaConfigSnapshot` | Data class | Immutable, serializable `FormaConfig`; `toJson()` / `fromJson()` (ignores unknown keys, unknown enum values fall back to defaults) |
| `FormaDefaults` | Object | Canonical default values |
| `FormaPresets` | Object | Built-in presets (Corporate, Playful, Minimal) |
| `FormaVersion` | Object | Library version, derived from `formaVersion` in `gradle.properties` |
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
| `FormaTheme` | @Composable | Master theme composable. A `customSeedColor` takes precedence over dynamic color and is combined with `paletteStyle` |
| `FormaDesign` | Object | `colorScheme`, `typography`, `shapes` (Material types, kept until 2.0) and the Material-free `colors`, `textStyles`, `shapeSet` |
| `FormaColors`, `FormaTextStyles`, `FormaShapeSet` | Data classes | Color roles, text styles and shape scale of the current theme as Forma types |
| `FormaAvatarStyle` | Data class | Avatar appearance rules |
| `FormaSurfaceStyle` | Data class | Legacy surface style (deprecated) |
| `FormaSpacing` | Object | Density-driven spacing values |
| `formaColorSchemeFromSeed()` | Function | CIELab/LCH palette generation |
| `FormaCallColors` | Data class | Answer/decline/hold semantic colors (answer colors harmonized with the primary hue in light and dark) |
| `formaShapes()` | Function | Roundness-scaled Material shapes |
| `FormaMaterialShapes` | Object | 36 expressive avatar polygons |
| `formaAvatarShape()` | @Composable | Shape lookup by index (0–35) |
| `rememberFormaMorphShape()` | @Composable | Animated shape morphing |
| `formaTypography()` | Function | Scaled Material typography |
| `FormaMotion` | Object | Composable animation specs |
| `FormaStaticMotion` | Object | Non-composable animation specs |
| 10 CompositionLocals | — | Theme value injection (`LocalFormaOverlayMode`, `LocalFormaFrameStyle`, …) |

### forma-components

**Primitives and surfaces**

| Component | Purpose |
|-----------|---------|
| `FormaText`, `FormaIcon` | Bridge primitives over Material `Text` / `Icon` |
| `FormaSurface` | Surface with roundness-scaled corners, overlay-aware colors (plain and clickable) |
| `FormaScaffold` | Scaffold with themed container color; `snackbarHost` slot |
| `FormaSnackbarHost`, `FormaSnackbarHostState` | Snackbars in Forma colors; queue state hides the Material host state |
| `FormaCircleBadge` | Circular badge surface |
| `FormaImmersiveOverlay` | Full-screen overlay container — sets `LocalFormaOverlayMode`, nested components auto-adapt |
| `FormaFrame` | Semantic surface wrapper (card/outlined/divider/none) |

**Grouping and lists**

| Component | Purpose |
|-----------|---------|
| `FormaExpressiveGroup` | Grouped container respecting frame style; entries are added with `item { }` (composables called directly in the lambda are not framed) |
| `FormaExpressiveCard`, `FormaGroupedItem`, `FormaGroupedCardContainer` | Card and grouped-item containers |
| `FormaSectionHeader` | Section header with optional icon, marked as heading |
| `FormaDivider` | Divider, visible only for frame style `Divider` |
| `FormaListItem` | Rich list item: headline, supporting text, avatar/badge or icon, trailing content; dims and reports disabled state |
| `FormaSwitchListItem`, `FormaSelectListItem`, `FormaSliderListItem`, `FormaTextFieldListItem` | List items with switch, selection (default dialog over `options`), slider or text field |
| `FormaAvatar` | Contact avatar: photo (falls back to icon/initials on load failure), initials, colorful tinting, gradient, morph-on-press |
| `FormaEmptyState` | Empty/error placeholder |
| `FormaSwipeToActionBox` | Swipe-to-action container |
| `FormaSwipeToDismissBox` | Swipe an entry out of a list; stays dismissed |
| `FormaAlphabetSideBar` | A–Z fast scroll sidebar |
| `rememberGridDragDropState`, `rememberRowDragDropState`, `rememberColumnDragDropState` | Drag-to-reorder state for lazy grids, rows and columns |

**Input and buttons**

| Component | Purpose |
|-----------|---------|
| `FormaTextField` | Text field respecting input style (filled/outlined), `embedded` variant |
| `FormaActionButton` | Four emphasis styles (Filled/Tonal/Outlined/Text), destructive and loading variants, overlay-aware |
| `FormaTonalIconButton`, `FormaIconButton`, `FormaTopBarIconButton` | Icon buttons |
| `FormaTooltip` | Text label on long press / hover for icon-only controls |
| `FormaExpressiveButton`, `FormaResetButton` | Rounded icon-tile button with press morph; reset button |
| `FormaCheckbox`, `FormaSwitch` | Checkbox and switch |
| `FormaFilterChip`, `FormaToggleButton`, `FormaSegmentedOptionRow`, `FormaOptionRow` | Option controls |
| `FormaWavySlider` | Canvas-based wavy slider (animates only while visible) |

**Dialogs and navigation**

| Component | Purpose |
|-----------|---------|
| `FormaDialog`, `FormaConfirmationDialog`, `FormaSelectionDialog` | Modal dialogs with animated entry/exit; `onDismissRequest` is called once |
| `FormaBottomSheet`, `FormaSheetState` | Modal bottom sheet; actions with `dismissOnClick` hide it; Forma state type instead of Material `SheetState` |
| `FormaDatePickerDialog`, `FormaTimePickerDialog`, `FormaNumberPickerDialog` | Date and time picker (string API) and phone-number picker |
| `FormaDropdownMenu`, `FormaDropdownMenuItem` | Dropdown menu |
| `FormaNavigationBar`, `FormaNavigationBarItem` | Bottom navigation bar |
| `FormaNavigationRail`, `FormaNavigationRailItem` | Vertical navigation for wide layouts |
| `FormaTabRow`, `FormaTab` | Tab row with primary indicator |
| `FormaTopAppBar`, `FormaMenuTopAppBar`, `FormaScrollBehavior` | Top app bar with custom title; variant with back button and title text; Forma scroll behavior type |
| `FormaFloatingActionButton` | FAB; `blurEnabled` is a translucent container, not a backdrop blur |
| `FormaScrollToTopButton` | Animated scroll-to-top |
| `FormaFullScreenLoadingIndicator`, `FormaLoadingIndicatorView`, `FormaContainedLoadingIndicatorView`, `FormaPullToRefreshBox`, `FormaPullToRefreshIndicator`, `FormaLinearProgressIndicator`, `FormaCircularProgressIndicator` | Loading states |

**Settings widgets** (`FormaSettingsWidgets.kt`, `FormaFloatingBar.kt`; planned to move to `forma-settings`)

`FormaPreviewTile`, `FormaPreviewTileRow`, `FormaAvatarShapeSelectorRow`, `FormaVisualOptionSelectorRow`,
`FormaInteractiveRoundnessSlider`, `FormaInteractiveFloatingBarSlider`, `FormaColorSwatchRow`.

### forma-provider

| Export | Purpose |
|--------|---------|
| `FormaThemeProvider` | `ContentProvider` serving the shared config; validates incoming JSON and ranges (`cardRoundness` 5–32, `fontScale` 0.5–2.0) |
| `FormaThemeClient` | Query / update / observe helpers; degrade gracefully without a provider |
| `FormaThemeContract` | Authority, URIs, columns, protocol version |
| `rememberSharedFormaConfig()` | Compose integration; queries run sequentially, provider changes arrive via `ContentObserver` and `ON_RESUME` |

### forma-screens

| Template | Purpose |
|----------|---------|
| `FormaListScreen` | Scaffold + TopBar + LazyColumn + FAB + scroll-to-top. The default top bar needs `onNavigateBack`; a custom bar can be passed via `topBar` |
| `FormaDetailScreen` | Scaffold + TopBar + sectioned LazyColumn; custom bar via `topBar` |

## Design Principles

1. **Semantic over prescriptive** — one config value changes every surface in the app
2. **Animation-native** — shape morphing, color transitions, motion specs integrated throughout
3. **Color harmony** — CIELab/LCH ensures vibrant, coherent palettes from any seed color
4. **Customization at scale** — 13 palettes × 36 shapes × 4 frames × 3 densities = thousands of permutations from one config
5. **UI-free core** — forma-core has zero Compose dependency; usable in non-UI contexts
6. **Backward compatible** — deprecated typealiases bridge import path changes across versions

## Open Topics

Status of 2026-12-29. Known problems and planned work that are **not** done yet. User-visible changes
that are done are listed in [CHANGELOG.md](CHANGELOG.md).

### UI definition layer (part of 2.0)

Structure, state and events as separate parts, in a new module `forma-ui`, part of 2.0 with a hard rule
(apps cannot import the individual components); built after the signature redesign. Draft under Phase 6 above.

### API cleanup for 2.0.0 (breaking, planned as one step)

Details, rationale and migration notes per item: [API-KONSISTENZ.md](API-KONSISTENZ.md). Decisions taken:

- Contact/call building blocks move to a new module `forma-contacts`; settings widgets to `forma-settings`.
- No Material types in public signatures (own Forma types for sheet state, scroll behavior, colors, elevation).
- `FormaConfig` becomes a plain data class; the interface and `FormaConfigSnapshot` as separate type go away.
- `forma-core` stays an Android library (rule in `AGENTS.md`: no UI imports).
- Parameter budget: no public composable with ~30 parameters (`FormaListItem` has 30, `FormaTextField` 19, `FormaAvatar` 18, `FormaDialog` 16); group into content, behavior and appearance (parameter objects, slots). The `@param` KDoc of the public composables is written **after** this redesign, not before.
- Further items: one screen scaffold with an always-present top bar, one group container, one corner/elevation/color
  API, removal of dead config fields (`navBarStyle`, `iconOnlyNav`, `flipBottomNav`, `uiBlur`, …) and of the
  deprecated surface-style family, one reorder state, a real backdrop blur for the FAB (or removal of `blurEnabled`).

### Known gaps without API impact

- **Density coverage:** `FormaSpacing` covers list items, headers, empty states, action buttons, dialogs and screens. Text fields, chips, icon buttons and the navigation bar/rail still use fixed Material sizes (Material does not expose their height).
- **Performance:** a code review (not a measurement, no profiler/benchmark run) fixed the `BoxWithConstraints`
  (SubcomposeLayout) per `FormaAvatar`, the `Path` allocated per frame in `FormaWavySlider`, a new morph shape per
  recomposition in `FormaSelectionRow`, and missing `key`s in the selector rows. Left as is, as the effect is limited to
  the short animation of the touched element: animated values read during composition in `FormaSelectionRow`,
  `FormaPreviewTile` and `FormaExpressiveButton` (they recompose per frame while animating), and
  `formaAvatarShape(index)` creating a new polygon shape per call. The `:macrobenchmark` module (cold start, scrolling
  the 1000-entry contact list and the catalog) builds, but has not been run yet: it needs a physical device, and
  there are no baseline numbers, nor a before/after comparison of the changes above.
- **`samsungOneFontFamily`:** now decides by measured text width against `Typeface.DEFAULT` instead of by reference
  (try `samsung-one`, then `sec`, else sans-serif). Not yet verified on a Samsung device; the sample's „Manual checks“
  screen shows the three fonts side by side.
- **Accessibility:** a formal audit is still open (Phase 4). Fixed: minimum instead of fixed heights for dialog and reset buttons, TalkBack actions for swipe, slider semantics, 48 dp targets (top bar buttons, dialog close button, alphabet sidebar, expressive button tiles), per-letter buttons in the alphabet sidebar, and a debug log warning (`FormaA11y`) for icon-only controls without `contentDescription`. The alphabet sidebar rows stay 18 dp tall (the 48 dp touch area is its width).
- **Tests:** pickers, bottom sheet and dropdown items have screenshots (the dropdown popup window cannot be captured by Robolectric, so only its items are rendered inline). Tooltip and pull-to-refresh are covered by behavior tests only (their windows or endless animations cannot be captured). The swipe-to-action drag and the reorder overscroll request are covered by `FormaGestureTest`; the real long-press drag of the reorder lists and the swipe-to-dismiss drag are not gesture-tested.
- **Material in app code:** `scripts/check-app-material-imports.sh` (CI step) fails if an app module imports Material 3; the sample is clean. The public library API still exposes Material types until 2.0, see API-KONSISTENZ.md.
- **CI:** the first Linux run failed 330 of 445 tests, all screenshot comparisons: references recorded on Windows do not
  match the Linux rendering. They are now recorded on Linux by the manual workflow `record-screenshots.yaml`. Until
  that has run once and a CI run is green, the screenshot step in `build.yaml` keeps `continue-on-error`; remove it
  afterwards. Screenshots can no longer be verified locally on Windows.
- **Sample app:** the smoke test only checks that composition does not crash; layout and behavior of the catalog sections are not verified visually.
- **Not verified on a device:** blur-behind restore (`FormaApplyDialogBlurBehind`), TalkBack behavior of the
  changed semantics, the harmonized light call colors, the 48 dp touch targets and the Samsung font. The sample's
  „Manual checks“ screen (Catalog → Screen templates) shows each with the real component and what to look for.
- **Dependencies:** Material 3 is pinned to an alpha (`1.5.0-alpha18`).
