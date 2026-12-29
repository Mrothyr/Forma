# API-Konsistenz und geplante Bereinigung (2.0.0)

Sammlung von Stellen, an denen die API durch **Sonderfälle, Doppelungen oder Altlasten** gewachsen ist.
Für jeden Punkt gibt es zwei Stufen:

- **Jetzt (Erweiterung):** abwärtskompatible Lösung, die den Fehler oder die Lücke entschärft (MINOR/PATCH).
- **Ziel (Bereinigung):** inkompatible Endform, die den Sonderfall beseitigt. Alle Bereinigungen werden in
  **einem** MAJOR-Schritt (`2.0.0`) umgesetzt, damit Host-Apps nur einmal migrieren müssen.

Stand: Auswertung des Repos am 2026-12-29. Befunde mit „(ungeprüft)“ stammen aus einem Review-Durchlauf, der
nicht gegen den Compiler oder eine laufende App bestätigt wurde.

---

## 1. Screens und Top-Bar

| | |
|---|---|
| **Befund** | `FormaListScreen` zeigt die Top-Bar nur mit `onNavigateBack`; ohne Back-Callback ist `title` wirkungslos. `FormaDetailScreen` hat immer eine Bar, aber weder `listState`, `filterBar` noch Scroll-to-Top. Beide bauen fest `FormaMenuTopAppBar`, obwohl `FormaTopAppBar` die allgemeine Form ist; der Name „Menu“ passt nicht (es ist eine Zurück-Leiste). Hestia (`MainScreen`) umgeht das mit einem eigenen `FormaScaffold` + `FormaTopAppBar`, weil ein fester `title: String` nicht reicht. |
| **Jetzt** | Optionaler Slot `topBar` an `FormaListScreen`/`FormaDetailScreen` (umgesetzt, `f0c264d`). KDoc erklärt das `title`-Verhalten. |
| **Ziel** | Ein einziges `FormaScreen`-Gerüst: Scaffold + **immer** `FormaTopAppBar` + optional `filterBar`, `fab`, Scroll-to-Top. `FormaListScreen`/`FormaDetailScreen` werden dünne Varianten darauf (oder entfallen). `title: String?` + `onNavigateBack: (() -> Unit)?` für den Standardfall, `topBar`-Slot für Sonderfälle; `FormaMenuTopAppBar` wird umbenannt (`FormaBackTopAppBar`) oder entfällt. Gleiche Parameter in beiden Screens (`listState`, `scrollToTop`, `topBarActions`, `fab`). |
| **Migration** | Aufrufe von `FormaListScreen(title, onNavigateBack)` bleiben; Screens ohne Bar setzen `title = null`. |

## 2. Gruppierte Container: drei Konzepte für dasselbe

| | |
|---|---|
| **Befund** | `FormaExpressiveGroup` (Scope mit `item{}`), `FormaGroupedItem` (Surface mit Gruppenform), `FormaGroupedCardContainer` (zwei Overloads) und `FormaFrame` rendern gruppierte Zeilen auf leicht unterschiedliche Weise. `FormaGroupedItem` kennt `LocalFormaFrameStyle` und Elevation nicht, `FormaFrame` schon. In `FormaFrame` sind `Divider` und `None` identisch, und ein Divider wird dort gar nicht gezeichnet. Der Name „Expressive“ ist ein Präfix ohne Bedeutung (`FormaExpressiveButton` ist ein Icon-Tile mit Label, nicht Material-„Expressive“). |
| **Jetzt** | KDoc für `item{}` (umgesetzt, `3e037f7`); Sample nutzt `item{}`. |
| **Ziel** | Ein Gruppen-Container (`FormaGroup`) mit `item{}`-Scope, intern `FormaFrame`. `FormaGroupedItem`, `FormaGroupedCardContainer` und die Überladungen entfallen oder werden `internal`. Direkte Composables im Lambda werden entweder unterstützt (Layout-basiert) oder per Compiler-Hinweis (`@DslMarker`) verhindert. Das `Expressive`-Präfix entfällt (`FormaCard`, `FormaIconTileButton`). |

## 3. Ecken, Formen, Radien: mehrere parallele APIs

| | |
|---|---|
| **Befund** | `formaCornerDp`, `formaCornerShape`, lokale `corner()` in `formaShapes`, zwei `formaGroupedItemShape`-Überladungen (Dp bzw. Int, bei Aufruf nur mit `index`/`total` mehrdeutig). Komponenten mischen `formaCornerDp(16, roundness)`, `RoundedCornerShape(cardRoundness.dp)` (`FormaSwipeToActionBox`) und feste `14.dp`/`16.dp` (`FormaTopBar`, `FormaFloatingBar`). Die Werte `20`/`4` stehen mehrfach als Literal. KDoc sagt `cardRoundness` 5–32, `formaRoundnessScale` klemmt auf 5–48. |
| **Jetzt** | Fehlende Nutzung von `formaCornerDp` nachziehen; Konstanten in `FormaShapeDefaults` ergänzen. |
| **Ziel** | Eine Eingangsfunktion `FormaShapes` (Composable-Zugriff `FormaDesign.shapes.card`, `.item`, `.control`), ein dokumentierter Bereich für `cardRoundness`. Alle Komponenten beziehen Formen ausschließlich daraus; Überladungen werden bereinigt. |

## 4. Elevation

| | |
|---|---|
| **Befund** | `FormaElevation` (0/3/6 dp), `formaElevationDp(FormaElevationStyle)` (0/1/4 dp) und feste `shadowElevation`-Literale (z. B. `6.dp`, `2.dp`) in Dialogen und Buttons existieren nebeneinander. `FormaElevation.Raised` (3) und `FormaElevationStyle.Raised` (4) widersprechen sich. |
| **Jetzt** | Literale durch die beiden vorhandenen Quellen ersetzen. |
| **Ziel** | Eine Quelle: `FormaElevationStyle` bestimmt Stufen (`FormaDesign.elevation.card`/`.floating`), `FormaElevation`-Objekt entfällt. |

## 5. Overlay-Modus und Farbauflösung

| | |
|---|---|
| **Befund** | Die Overlay-Logik (`Color.White.copy(0.1f)`, `Color.Unspecified` als „nimm Default“) ist in `FormaSurface` (2×), `FormaCircleBadge`, `FormaGroupedItem`, `FormaActionButton`, `FormaTonalIconButton` und `FormaIconButton` kopiert. Andere Komponenten (`FormaSwipeToActionBox`, `FormaWavySlider`) setzen dagegen Theme-Farben direkt als Default-Parameter. |
| **Jetzt** | Interne Hilfsfunktion `resolveFormaContainerColor(color, overlayAlpha, default)`. |
| **Ziel** | Einheitliche Konvention: `Color.Unspecified` bedeutet überall „aus Theme/Overlay“; `FormaColors`-Rollen (`FormaDesign.colors.container`, `.onContainer`) lösen Overlay zentral auf. Default-Parameter mit Theme-Farben entfallen. |

## 6. Sprechende Namen und falsch platzierte Dateien

| Befund | Ziel |
|---|---|
| `FormaFloatingActionButton` liegt in `FormaFrostedFAB.kt`; der Blur ist nur ein Alpha-Overlay auf einer Farbfläche (kein Backdrop-Blur). | Datei und Name angleichen. Der wirkungslose `RenderEffect` ist entfernt (Zwischenstand: nur 85 % Transluzenz). **Entschieden:** echter Backdrop-Blur wird in 2.0 geprüft (Inhalt in `GraphicsLayer` aufzeichnen, `FormaBackdropState` + Modifier am Host, `backdrop`-Parameter am FAB); sonst `blurEnabled` entfernen. |
| `FormaLoadingIndicatorView`, `FormaFullScreenLoadingIndicator`, `FormaContainedLoadingIndicatorView`, `FormaLinearProgressIndicator` (Suffix „View“ nur bei zweien). | Ein Namensschema (`FormaLoadingIndicator`, `…Contained`, `…FullScreen`). |
| `FormaExpressiveUI.kt` (≈1800 Zeilen) bündelte ~25 unabhängige Komponenten. | **Erledigt:** aufgeteilt in `FormaGroup.kt`, `FormaListItem.kt`, `FormaExpressiveButton.kt`, `FormaSettingListItems.kt`, `FormaOptionControls.kt`, `FormaSettingsWidgets.kt` (letztere wandert mit `forma-settings` aus). Kein API-Bruch. |
| `FormaInteractiveFloatingBarSlider`, `FormaInteractiveRoundnessSlider`, `FormaAvatarShapeSelectorRow`, `FormaPreviewTile*`, `FormaColorSwatchRow` sind Einstellungs-UI der Sample-App. | **Entschieden:** In ein eigenes optionales Modul `forma-settings` verschieben. |
| Domänenspezifisches in einem generischen Design-System: `FormaCallColors`/`LocalCallColors`, `callScreenAvatarShapeId`, `FormaNumberPickerDialog` (Telefonnummern), `FormaAlphabetSideBar`, Voicemail-Sonderfall in `FormaAvatar` (`"voicemail://icon"` und lokalisierte Namen), `contactInitials`. | **Entschieden:** Auslagern in ein neues Modul `forma-contacts`. Der Voicemail-Sonderfall im Avatar wird durch einen Erweiterungspunkt (`avatarContent`-Slot o. ä.) ersetzt, die Namensvergleiche entfallen. |
| `contactInitials(name, useTwo)` wird mit `style.gradient` aufgerufen (Anzahl der Initialen hängt am Gradient-Flag). | Eigener Parameter `initialsCount`. |

## 7. Parameter-Wildwuchs: `FormaListItem` & Co.

| | |
|---|---|
| **Befund** | `FormaListItem` hat ~30 Parameter; Leading-Inhalt kann aus `leadingContent`, `selected`-Check, `avatarName`+`photoUri`+`badge*` (jetzt umgesetzt) oder `leadingIcon` kommen, in fester Rangfolge. Trailing analog (`trailingIcon`, `trailingContent`). `FormaSelectListItem` hat drei Wege zur Auswahl-UI (`onShowSelection`, `selectionDialog`, jetzt zusätzlich Standarddialog). `FormaDialog` kennt `confirmButton`/`dismissButton` (Slots) **und** `confirmAction`/`dismissAction` (Datenobjekte). `FormaTextField` hat `leadingIcon` und `leadingContent`. |
| **Jetzt** | Rangfolge im KDoc festhalten; Standarddialog als Fallback. |
| **Ziel** | Slot-basierte Leading-/Trailing-API mit kleinen Hilfstypen (`FormaLeading.Avatar(...)`, `.Icon(...)`, `.Check`), nur ein Weg je Funktion. Beim Dialog entweder Slots oder `FormaDialogAction`, nicht beides. **Parameter-Budget:** Ein Design-System, dessen Zweck Abstraktion ist, darf keine 30-Parameter-Funktionen anbieten. Gemessen (öffentliche Funktionen in den Modulen): `FormaListItem` 30, `FormaTextField` 19, `FormaAvatar` 18, `FormaDialog` 16, `FormaSelectionDialog` 14, `FormaSelectListItem` 14; 10 von 78 Funktionen haben ≥ 12 Parameter (`FormaText` mit 17 spiegelt bewusst `Text` und ist davon ausgenommen). Gruppieren nach Zuständigkeit statt flach: Inhalt (Headline, Supporting, Slots), Verhalten (Klick, Auswahl, `enabled`), Aussehen (Farben, Stile als `FormaXxxDefaults.colors()`-artige Objekte wie bei Material). Richtwert: höchstens ~8–10 Parameter je Composable, der Rest über Slots und Parameterobjekte. |
| **`@param`-KDoc** | **Entschieden:** Die Parameterbeschreibungen der öffentlichen Composables werden erst nach dieser Neuordnung geschrieben, nicht vorher, weil sich die Signaturen ändern (Stand heute: Top-Level- und Mitglieds-KDoc ist vollständig, `@param` fehlt bei vielen Funktionen). |

## 8. Dialog-API

| | |
|---|---|
| **Befund** | `FormaDialogAction.onClick` und `dismissOnClick` verlangen, dass `onClick` **nicht** selbst `onDismissRequest` ruft (sonst doppelt, vgl. Fix `d46406f`). `LocalFormaDialogDismiss` hat den Typ `((() -> Unit) -> Unit)?` und ist schwer zu verstehen. `FormaBottomSheet` hat kein `transitionTimeScale`, `showCloseButton`, `closeLabel`; `FormaDialog` schon. `blurEnabled` wird pro Aufruf übergeben, obwohl `FormaConfig.uiBlur` existiert, aber **nirgends ausgewertet** wird. `FormaApplyDialogBlurBehind` ist öffentlich und verändert Fensterattribute ohne Wiederherstellung (ungeprüft). `FormaSelectionDialog` blendet den Dialog nach `delay` aus; die Verzögerung wird als Zeit-Skala (`transitionTimeScale`) an jede Funktion durchgereicht. |
| **Jetzt** | `dismissOnClick` auch im Sheet (`0bda389`). |
| **Ziel** | Ein `FormaDialogState`/`rememberFormaDialogState` mit `dismiss()` statt Callback-Locals; `FormaDialogAction.onClick` ohne Dismiss-Zuständigkeit (Typ `() -> Unit`, Schließen immer durch `dismissOnClick`). `uiBlur` und `transitionTimeScale` kommen aus Config/Theme, nicht pro Aufruf. `FormaApplyDialogBlurBehind` wird `internal`. |

## 9. Konfiguration (`FormaConfig`)

| | |
|---|---|
| **Befund** | Tote Felder: `navBarStyle` (wird nur in einen Local geschrieben, niemand liest ihn), `iconOnlyNav`, `flipBottomNav`, `uiBlur`, `callScreenAvatarShapeId` (kein Konsument außerhalb von `forma-core`). `navBarStyle` und `avatarShapeId`/`callScreenAvatarShapeId` sind rohe `Int`s statt Enum/ID-Typ, `fontFamilyId` ein `String`; zugleich gibt es das Enum `FormaExpressiveAvatarShape` und `FormaFontFamilyIds`. `showCards`/`showDividers` sind `@Deprecated` und werden trotzdem durchgereicht (`FormaSurfaceStyle`, `LocalFormaSurfaceStyle`, `formaSurfaceStyle()`, `rememberFormaSurfaceStyle()`). `FormaConfig` ist ein Interface mit 25 Mitgliedern (jedes neue Feld bricht Implementierer) und wird von `FormaConfigSnapshot` mit einem 25-teiligen Konstruktor implementiert. Die Version steht an sechs Stellen (`gradle.properties`, `FormaVersion`, `sample/build.gradle`, vier Modul-Fallbacks). Der Provider liefert als Default `FormaPresets.Playful`, `FormaTheme()` ohne Config dagegen `FormaDefaults`. |
| **Jetzt** | Sentinel `CUSTOM_PRIMARY_COLOR_UNSET` deprecatet (`de50c44`); Wertebereiche im Provider geprüft (`51601bb`); JSON vorwärtskompatibel (`0d8bc0c`). |
| **Ziel** | Tote Felder entfernen oder implementieren. Typisierte Werte: `FormaAvatarShape` (Enum, serialisierbar mit stabilen IDs), `FormaFontFamily`, `FormaNavBarStyle`. **Entschieden:** `FormaConfig` wird eine reine Datenklasse (heutiger Inhalt von `FormaConfigSnapshot`); das Interface und `FormaConfigSnapshot` als zweiter Typ entfallen. `FormaTheme`, `rememberSharedFormaConfig` und der Provider arbeiten nur noch damit; Host-Apps konvertieren ihre Preferences per Konstruktor/`copy`. Neue Felder erhalten Default-Werte im Konstruktor (kein Bruch bei Aufrufern mit benannten Argumenten). Deprecated-Felder und `FormaSurfaceStyle`-Familie sowie beide `*Compat.kt`-Dateien entfernen. Version nur in `gradle.properties` pflegen (sechs Stellen heute) und daraus ableiten. Provider-Default und Library-Default angleichen; `PROVIDER_VERSION` auf 2 erhöhen, falls das Schema bricht. |

## 10. Primitive und durchsickernde Material-Typen

| | |
|---|---|
| **Befund** | Die Primitive-Regel fordert `FormaText`/`FormaIcon`/`FormaDesign`. In der öffentlichen API erscheinen dennoch M3-Typen: `CheckboxColors`, `FloatingActionButtonElevation`, `TopAppBarScrollBehavior`, `SheetState`, `PullToRefreshState`, `FabPosition`, `WindowInsets`. Es gibt `FormaText`/`FormaIcon`, aber keine Primitive für Slider, Progress-Spinner, Switch (nur `FormaSwitch`-Komponente), Button; M3 `Slider`, `CircularProgressIndicator`, `TextButton`, `Surface` werden in Komponenten direkt genutzt. `FormaDialogs.kt` nutzt `MaterialTheme(shapes = …)` direkt. |
| **Jetzt** | Umgesetzt (additiv, mit Vorrang vor dem Material-Parameter): `FormaSheetState` (`state` an `FormaBottomSheet`), `FormaScrollBehavior` (`behavior` an den Top-Bars), `FormaCheckboxColors` (`colorSet`), `FormaFabElevation` (`fabElevation`), `FormaFabPosition` (`fabPosition` an `FormaScaffold`), `FormaPullToRefreshState`, `FormaSnackbarHostState` und der `snackbarHost`-Slot. Außerdem die Material-freien Designtypen `FormaColors`, `FormaTextStyles`, `FormaShapeSet` (`FormaDesign.colors`/`.textStyles`/`.shapeSet`). Neue Komponenten für Lücken aus Hestia/Kallisto/connect-you: `FormaCircularProgressIndicator`, `FormaPullToRefreshBox`, `FormaSnackbarHost`, `FormaTabRow`/`FormaTab`, `FormaTimePickerDialog`, `FormaTooltip`, `FormaNavigationRail`, `FormaSwipeToDismissBox`. |
| **In 2.0 entfernen** | Die Material-Parameter `sheetState`, `scrollBehavior`, `colors` (Checkbox), `elevation` (FAB), `floatingActionButtonPosition`, `snackbarHostState` und die Material-Variante von `FormaPullToRefreshIndicator`; `FormaDesign.colorScheme`/`.typography`/`.shapes`; die Theme-Bausteine mit Material-Rückgabe (`formaColorSchemeFromSeed`, `formaShapes`, `formaTypography`, `FormaTypography`, `FormaLightColorScheme`/`FormaDarkColorScheme`, `toAmoledColorScheme`, `formaCallColors(ColorScheme, …)`) werden `internal`. `api libs.material3` in `forma-theme` wird `implementation`. Danach: Prüfschritt, der Material-Importe in App-Modulen verbietet. |
| **Noch ohne Forma-Gegenstück** | `FloatingToolbar`/`ShortNavigationBar` (Kallisto), `ListItem` (M3, connect-you), `AlertDialog` (→ `FormaDialog`), `SegmentedButton` (→ `FormaSegmentedOptionRow`). |
| **Ziel** | **Entschieden:** Alle Material-Typen werden gekapselt. Öffentliche Signaturen verwenden Forma-Typen (`FormaCheckboxColors`, `FormaSheetState`, `FormaScrollBehavior`, `FormaPullToRefreshState`, `FormaFabElevation`, …), die intern auf M3 abgebildet werden. Ein vollständiger, kleiner Satz an Bridge-Primitiven. Das ist der größte Einzelposten der Bereinigung. |

## 11. Drag & Drop

| | |
|---|---|
| **Befund** | `GridDragDropState`, `RowDragDropState`, `ColumnDragDropState` sind Copy-Paste. Alle haben ein ungenutztes `scope`; `scrollChannel` ist öffentlich und rendezvous; `RowDragDropState` hat Auto-Scroll-Feld ohne Sender. Der Konstruktor ist `internal`, die Zustandsklassen sind aber öffentlich. Hit-Tests nutzen inklusive Bereiche. |
| **Jetzt** | Fehler beheben (ungenutzte Felder, `rememberUpdatedState` für `onMove`). |
| **Ziel** | Ein generischer `FormaReorderState` mit Achsen-Strategie, Auto-Scroll als Callback statt öffentlichem Channel. |

## 12. Texte und Barrierefreiheit in der API

| | |
|---|---|
| **Befund** | Englische Default-Strings als Parameterwerte (`"Back"`, `"Scroll to top"`, `"Select number"`, `"Close"`, `"Confirm"`, `"Cancel"`, `"Selected"`, `"Select option"`, `" dp"`) und englische Shape-Labels im Enum `FormaExpressiveAvatarShape`. Ein Icon-Button ohne `contentDescription` bleibt unbeschriftet ohne Warnung. Mehrere Komponenten setzen keine `Role`/Semantics (Avatar-Klick, `FormaWavySlider`, `FormaAlphabetSideBar`, Swipe-Aktionen). |
| **Jetzt** | `strings.xml` in `forma-components` mit Defaults ergänzen (nicht inkompatibel, wenn die Signaturen `String`-Defaults behalten, nur der Wert kommt aus `stringResource`). |
| **Ziel** | `contentDescription` bei reinen Icon-Buttons Pflichtparameter; Labels als `@StringRes` oder `stringResource` im Default; Shape-Labels aus dem Enum entfernen (Anzeige gehört der App). |

## 13. Modul- und Paketschnitt

| | |
|---|---|
| **Befund** | `forma-provider` deklariert `implementation project(':forma-theme')`, nutzt es aber nicht. `forma-core` ist `android-library`, obwohl „reines Kotlin“ gefordert wird (Plugin `kotlin-serialization` vorhanden); KDoc in `forma-core` verweist auf Theme-Symbole (`formaAvatarShape`, `FormaTheme`), die dort nicht auflösbar sind. `LocalScrollToTopBottomPadding`/`LocalShowFloatingNavBar` (Nav-Bar-Konzepte) liegen in `FormaScrollToTop.kt`. Die Namespaces der Module (`…forma.core`, `…forma.theme`) entsprechen nicht dem Paket (`net.meekorah.forma`). Mehrere Klassen kommen doppelt vor (`net.meekorah.forma.FormaSurfaceStyle` und Alias `…component.FormaSurfaceStyle`). |
| **Jetzt** | Ungenutzte Abhängigkeit entfernen. |
| **Ziel** | **Entschieden:** `forma-core` bleibt Android-Library; `AGENTS.md` wird präzisiert („keine Compose-/Android-UI-Imports“ statt „reines Kotlin“), KDoc-Verweise auf Theme-Symbole werden entfernt. Paketstruktur je Modul (`net.meekorah.forma.core`, `.theme`, `.components`, `.screens`, `.provider`) mit sauberer Trennung; alle Aliase entfernen. |

## 14. Folgepunkt nach 2.0: Struktur- und Datenschicht (`forma-ui`)

| | |
|---|---|
| **Befund** | Die Struktur eines Screens steht im Compose-Code der App und ist dort mit den Daten vermischt. Forma besitzt als einzige Datenschicht die geteilte Konfiguration; für Inhalte (Listen, Texte, Eingaben) gibt es kein Bindungsmodell. Die Komponenten sind überwiegend zustandslos (Zustand rein, Callback raus), die Logik liegt in der App (Beispiel: `ThemeViewModel`, `ThemeEvent`, `reduceThemeEvent` im Sample). |
| **Ziel** | Eine Beschreibung der UI (App → Screen → Zeile → Spalte → Feld), die einmal definiert wird, und eine Datenschicht mit **Zustand** (Ausgaben der Logik) und **Ereignissen** (Eingaben der Nutzer), einseitig (`UI = f(state)`). Typisierte Schlüssel statt String-Namen (`FormaField<String>`, `FormaList<Contact>`), einmalige Effekte (Navigation, Dialoge) über einen eigenen Kanal. Erste Form: getypter Kotlin-Builder; eine serialisierte Beschreibung (JSON, teilbar über den Provider) bleibt möglich. Offene Punkte: lokaler Zustand (Cursor, Scroll, Swipe) gegen Ereignis, Listen-Diffs mit stabilen Schlüsseln, Validierung im Zustand, Ausstiege zu normalem Compose. Entwurf: `FORMA.md`, Phase 6. |
| **Grundprinzip** | **Struktur und Logik vermischen sich nicht.** Die UI einer App ist eine vordefinierte Struktur; die Logik spricht nur über getrennte, typisierte Daten (Ausgaben, Eingaben) mit ihr. Die Logik erzeugt oder ordnet keine UI-Elemente an, die Struktur beschafft keine Daten. Ausgaben sind **semantische Werte, keine Anzeigetexte** (`Fehler.Netzwerk`, `Anzahl = 3`); wie sie dargestellt werden, legt die Struktur fest. Durchsetzung technisch: Die App-Seite sieht nur Definition und Ein-/Ausgabetypen, nicht die einzelnen Bausteine (Sichtbarkeit, Prüfschritt wie `check-app-material-imports.sh` eine Ebene höher); der Elementsatz ist geschlossen. **Aktueller Code (1.x):** Apps dürfen die Komponenten weiter direkt zusammenstecken, nicht geprüft. **Ab 2.0:** harte Regel ohne Ausnahmen, kein Ausstieg zu freiem Compose in der UI-Schicht; ein Sonderfall braucht ein neues Element in der Definition. |
| **Folge für die Sichtbarkeit** | **Entschieden:** `forma-ui` ist Teil von 2.0, und die Regel ist dort von Anfang an hart. App-Module können die Einzelkomponenten (`FormaListItem`, `FormaText` …) nicht mehr importieren (Komponenten-Modul `internal` oder getrennt, die App sieht nur `forma-ui`). Das ist inkompatibel und gehört in den Bruch-Release. Aufweichen ist später möglich (z. B. benannte Erweiterungspunkte), eine harte Definition lässt sich lockern, eine lockere nicht verschärfen. |
| **Kompatibilität** | Das neue Modul selbst ändert keine bestehende Signatur. **Inkompatibel** ist die Sichtbarkeitsregel für Apps (siehe oben); sie ist Teil des 2.0-Bruchs. |
| **Reihenfolge** | Innerhalb von 2.0 **nach** der Signatur-Neuordnung von Punkt 7 und 10 (Parameter-Budget, Slots, keine Material-Typen), weil der Interpreter die Komponenten über ihre Signaturen ansteuert; die Sichtbarkeit der Einzelkomponenten wird erst danach geschlossen. Ein Wegwerf-Prototyp mit einem Screen (Kontaktliste mit Suche, Löschen und Rückfrage-Dialog) ist vorher möglich, um den Schnitt zu prüfen; er wird nicht veröffentlicht. |

---

## Umsetzungsreihenfolge für `2.0.0`

1. **Vorarbeit (nicht inkompatibel, jederzeit):** Bugs, tote Parameter implementieren, `strings.xml`, Datei-Splits, Lizenz-Header, Version an einer Stelle (Punkt 9).
2. **Entscheidungen** (siehe unten) sind getroffen; Umsetzungsdetails vor Beginn festlegen.
3. **Ein Bruch-Release:** Punkte 1–11, 13 und 14 gemeinsam; Punkt 6 (neue Module `forma-contacts`, `forma-settings`) und Punkt 12 im selben Release.
4. Nach der Signatur-Neuordnung: `@param`-KDoc für alle öffentlichen Composables ergänzen (Punkt 7).
5. `CHANGELOG.md` mit Abschnitt „Migration“ je Punkt; `@Deprecated`-Alias nur dort, wo Umbenennung ohne Verhaltensänderung möglich ist (Styleguide §7).
6. Zuletzt innerhalb von 2.0: Struktur- und Datenschicht `forma-ui` (Punkt 14) und Schließen der Sichtbarkeit der Einzelkomponenten für Apps.

## Entscheidungen (2026-12-29)

1. **Fach-Bausteine (Kontakte/Anrufe):** ausgelagert in neues Modul `forma-contacts` (Punkt 6).
2. **Einstellungs-Widgets:** eigenes Modul `forma-settings` (Punkt 6).
3. **Material-Typen in der öffentlichen API:** alle werden durch Forma-Typen gekapselt (Punkt 10).
4. **`FormaConfig`:** reine Datenklasse, Interface entfällt (Punkt 9).
5. **`forma-core`:** bleibt Android-Library, `AGENTS.md` wird präzisiert (Punkt 13).
6. **Struktur-/Logik-Trennung:** `forma-ui` ist Teil von 2.0, die Regel ist dort hart und ohne Ausnahmen; Aufweichen später möglich (Punkt 14).

Offen sind damit nur noch Umsetzungsdetails (Namen der neuen Typen und Module, Reihenfolge innerhalb von `2.0.0`).
