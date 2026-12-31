# Changelog

Alle nennenswerten Änderungen an Forma werden in dieser Datei festgehalten.

Das Format orientiert sich an [Keep a Changelog](https://keepachangelog.com/de/),
die Versionierung folgt [Semantic Versioning](https://semver.org/lang/de/).

## [Unreleased]

### Added

- Modul `:macrobenchmark` (Startzeit, Scroll-Ruckeln von Kontaktliste und Katalog) mit neuem Build-Typ `benchmark` und `profileable` in der Sample-App; neue Abhängigkeiten `benchmark-macro-junit4`, `androidx.test.ext:junit` und `uiautomator` (nur für dieses Modul). Die Sample-App zeigt außerdem eine Kontaktliste mit 1000 Einträgen als Demo-Screen.
- `FormaPullToRefreshIndicator` gibt es zusätzlich mit `FormaPullToRefreshState` statt des Material-Typs (die Material-Variante entfällt in 2.0).
- `FormaFabPosition` und der Parameter `fabPosition` an `FormaScaffold`: FAB-Position ohne Material-Typ (hat Vorrang vor `floatingActionButtonPosition`, der in 2.0 entfällt).
- `FormaFabElevation` und der Parameter `fabElevation` an `FormaFloatingActionButton`: Elevation ohne Material-Typ (hat Vorrang vor `elevation`, der in 2.0 entfällt).
- `FormaCheckboxColors` und der Parameter `colorSet` an `FormaCheckbox`: Checkbox-Farben ohne Material-Typ (hat Vorrang vor `colors`, der in 2.0 entfällt).
- `FormaScrollBehavior` mit `rememberFormaPinnedScrollBehavior()` und `rememberFormaEnterAlwaysScrollBehavior()` sowie der Parameter `behavior` an `FormaTopAppBar` und `FormaMenuTopAppBar`: Scroll-Verhalten der Top-Bar ohne Material-Typ (hat Vorrang vor `scrollBehavior`, der in 2.0 entfällt).
- `FormaSheetState` und `rememberFormaSheetState()` sowie der Parameter `state` an `FormaBottomSheet`: Bottom-Sheet-Zustand ohne Material-Typ (hat Vorrang vor `sheetState`, der in 2.0 entfällt).
- `FormaColors`, `FormaTextStyles` und `FormaShapeSet` sowie `FormaDesign.colors`, `.textStyles` und `.shapeSet`: Farb-, Schrift- und Formrollen des Themes als Forma-Typen ohne Material-Typen. `FormaDesign.colorScheme`/`.typography`/`.shapes` bleiben bis zur 2.0-Bereinigung.
- `FormaSwipeToDismissBox` (mit `FormaSwipeDirection`): Einträge aus einer Liste wegwischen; der Eintrag bleibt entfernt, im Gegensatz zu `FormaSwipeToActionBox`, das zurückschnappt.
- `FormaNavigationRail` und `FormaNavigationRailItem`: vertikale Navigation für breite Layouts, gleiche Farbsemantik wie `FormaNavigationBar`.
- `FormaTooltip`: Textlabel bei langem Drücken oder Hover für Icon-only-Elemente.
- `FormaTimePickerDialog`: Uhrzeit-Auswahl mit String-API (`HH:mm`), Gegenstück zu `FormaDatePickerDialog`.
- `FormaTabRow` und `FormaTab`: Tab-Leiste in Forma-Farben; Forma Settings nutzt sie.
- `FormaSnackbarHost`, `FormaSnackbarHostState` und `rememberFormaSnackbarHostState()` (mit `FormaSnackbarDuration`/`FormaSnackbarResult`); `FormaScaffold` hat einen `snackbarHost`-Slot.
- `FormaPullToRefreshBox` mit `FormaPullToRefreshState`/`rememberFormaPullToRefreshState()`: Pull-to-Refresh mit Forma-Indikator, ohne Material-Typen in der Signatur.
- `FormaCircularProgressIndicator` (unbestimmt und mit Fortschritt) als Forma-Spinner; `FormaActionButton` nutzt ihn für den Ladezustand.
- Forma Settings: Der Katalog zeigt jetzt rund 50 Komponenten in 23 Abschnitten (u. a. Buttons, Textfelder, Wavy Slider, Swipe, Umsortieren, Alphabet-Leiste, Dialoge, Bottom Sheet, Picker, Menü, Navigationsleiste, FABs, Overlay) und öffnet die Screen-Vorlagen als Beispiele, auch mit eigener Top-Bar (`topBar`-Slot). Texte auf Englisch und Deutsch.
- Deutsche Übersetzung der Standardtexte (`values-de`).
- `FormaListScreen` und `FormaDetailScreen` haben einen optionalen `topBar`-Slot für eine eigene Top-Bar (z. B. `FormaTopAppBar` mit eigenem Titel-Layout).

### Changed

- Forma Settings: Der Katalog zeigt jetzt auch `FormaScaffold` mit umschaltbarer FAB-Position (`fabPosition`) und `snackbarHost`-Slot sowie `FormaFullScreenLoadingIndicator` (zwei neue Demo-Screens); der Smoke-Test komponiert alle Demo-Screens.
- Forma Settings: Neuer Demo-Screen „Manuelle Prüfungen“ für Punkte, die kein Test abdeckt (Samsung-Schrift, Anruf-Farben, Dialog-Weichzeichner, 48-dp-Touch-Flächen, TalkBack): echte Komponente plus erwartetes Verhalten.
- Forma Settings: Die Dichte-Einstellung nennt, worauf sie wirkt und was die festen Material-Größen behält.
- Die Dichte (`FormaDensity`) wirkt jetzt auf Listeneinträge (Innenabstand, Abstand zum Avatar, Mindesthöhe, Avatar-Größe), Gruppen-/Karten-Überschriften und Leerzustände sowie auf die Einstellungs-Zeilen (Option-, Slider-, Text-Zeilen). `Standard` entspricht den bisherigen Werten; `Compact` und `Comfortable` sehen anders aus.
- Die Dichte wirkt jetzt auch auf `FormaActionButton` (Mindesthöhe und Innenabstand), `FormaExpressiveButton` (Standardgröße) und Dialoge (Innenabstände, Abstand und Höhe der Aktions-Buttons, Auswahlzeilen). Textfelder, Chips, Icon-Buttons und Navigationsleisten behalten die festen Material-Größen. `Standard` ist unverändert.
- `FormaScaffold` vereint seine zwei Scaffold-Aufrufe zu einem; Verhalten unverändert.
- Forma Settings: Der Theme-Tab nutzt Forma-Komponenten statt Material-Bausteinen, alle Texte kommen aus String-Ressourcen (Englisch und Deutsch), Paletten, Modi und Stile werden übersetzt angezeigt, und die aktuell gewählte Palette ist im Auswahldialog markiert. App-Name und Tabs sind lokalisiert („Forma Einstellungen“).
- `forma-provider` hängt nicht mehr von `forma-theme` ab (die Abhängigkeit war ungenutzt); das Modul benötigt nur `forma-core`.
- `RowDragDropState` und `ColumnDragDropState` teilen sich eine interne Implementierung. Dadurch meldet `RowDragDropState.scrollChannel` jetzt – wie `ColumnDragDropState` – das Überscrollen am Rand (bisher blieb der Channel leer).
- `FormaSliderListItem` zeigt ohne `valueLabel` bei Wertebereichen mit Spanne ≤ 1 (z. B. 0..1) zwei Nachkommastellen statt nur 0 oder 1.
- `FormaFloatingActionButton(blurEnabled = true)`: Der wirkungslose `RenderEffect` ist entfernt, die Optik (85 % Transluzenz, feste Schattenhöhe) bleibt; KDoc beschreibt das Verhalten ehrlich.
- `formaCallColors` leitet die Antwort-Farben im Light-Modus wie im Dark-Modus aus Primary-Hue ab (bisher feste Grüntöne). Mit dem Standard-Hue ergibt das etwa `#066E29` (Antwort), `#9EF7A7` (Container) und `#002200` (Text auf Container).
- `FormaDivider` zeigt ohne `visible` nur noch beim Frame-Stil `Divider` eine Linie (wie `FormaExpressiveGroup` und die Dokumentation); bei `None` entfällt sie.
- Die Standardtexte der Komponenten („Back“, „Close“, „Confirm“, „Cancel“, „OK“, „Selected“, „Select option“, „Select number“, „Scroll to top“) stammen aus String-Ressourcen statt aus Literalen; die Parameter-Signaturen bleiben unverändert. Nicht übersetzt bleiben Einheiten (`dp`).
- Die Forma-Version wird nur noch in `gradle.properties` (`formaVersion`) gepflegt; `FormaVersion`, die Maven-Publikationen und die Sample-App leiten sich daraus ab.
- `FormaSelectListItem` öffnet ohne `onShowSelection`/`selectionDialog` einen Standard-`FormaSelectionDialog` über `options` und meldet die Wahl per `onValueChange`; bisher geschah beim Klick nichts.
- `FormaListItem` zeigt bei gesetztem `avatarName` einen `FormaAvatar` (inkl. `photoUri`, `badgeIcon`, `badgeColor`); bisher wurden diese Parameter ignoriert.
- `customSeedColor` hat nun Vorrang vor der dynamischen Wallpaper-Farbe, wie in der Doku beschrieben.

### Fixed

- Samsung-One-Schrift: Ob das Gerät die Schrift hat, wird nicht mehr per Objektvergleich mit `Typeface.DEFAULT` entschieden (unzuverlässig), sondern an der gemessenen Textbreite. Ohne Samsung-Schrift fällt die Auswahl auf Sans-Serif zurück.
- `FormaImmersiveOverlay` setzt die Inhaltsfarbe jetzt auf Weiß: Text und Icons ohne eigene Farbe waren auf dem schwarzen Hintergrund kaum lesbar, obwohl die Doku „helle Schrift auf dunklem Grund“ zusagte.
- Performance (Code-Review, nicht gemessen): `FormaAvatar` nutzt keine `BoxWithConstraints` mehr (kein SubcomposeLayout pro Listenzeile; Optik unverändert), `FormaWavySlider` legt den Wellenpfad nicht mehr pro Frame neu an, `FormaSelectionRow` erzeugt die Morph-Form nicht mehr bei jeder Recomposition, und die Auswahlzeilen `FormaAvatarShapeSelectorRow`/`FormaVisualOptionSelectorRow` setzen `key`s.
- `FormaWavySlider`: Der Griff wird an beiden Enden nicht mehr zur Hälfte abgeschnitten.
- Barrierefreiheit: Die Aktions-Buttons der Dialoge und `FormaResetButton` haben nur noch eine Mindest- statt einer festen Höhe (Text wird bei großer Schrift nicht mehr abgeschnitten). `FormaSwipeToActionBox` und `FormaSwipeToDismissBox` bieten ihre Wisch-Aktionen zusätzlich als TalkBack-Aktionen an. `FormaWavySlider` meldet Wert und Bereich und nimmt Fortschritt von Barrierefreiheitsdiensten an. `FormaTopBarIconButton` und der Zurück-Button der Top-Bar haben ein Touch-Ziel von mindestens 48 dp (die Leiste wird dadurch um etwa 4 dp luftiger).
- Barrierefreiheit (Reste): Der Schließen-Button der Dialoge hat ein Touch-Ziel von 48 dp (Optik unverändert 34 dp). `FormaAlphabetSideBar` hat eine 48 dp breite Touch-Fläche, reagiert auch auf einfaches Tippen und stellt jeden Buchstaben als Schaltfläche für TalkBack bereit. `FormaExpressiveButton` ist mindestens 48 dp hoch. `FormaIconButton`, `FormaTonalIconButton`, `FormaTopBarIconButton` und `FormaExpressiveButton` ohne Label schreiben in debugbaren Apps eine Warnung ins Log (Tag `FormaA11y`), wenn die `contentDescription` fehlt.
- FormaDialog mit Titel konnte mit eingeschalteter Barrierefreiheit (TalkBack) eine IllegalStateException auslösen: Die klickbare Fläche zum Schließen war der Elternknoten des Dialog-Fensters (paneTitle), und Compose kann die Semantik dieser Kombination nicht zusammenführen. Die Schließen-Fläche liegt jetzt als Geschwister hinter dem Dialog.
- Forma Settings: Im Theme-Tab erschienen leere Zeilen mit Rahmen zwischen den Einstellungen (leere `item { }`-Blöcke); sie sind entfernt.
- `FormaPreviewTile` ist für TalkBack ein einziges auswählbares Element (Rolle „RadioButton“, ausgewählt-Zustand) statt zweier überlappender Klickziele.
- `toneColor` bleibt bei NaN-Chroma nicht mehr in einer Endlosschleife hängen.
- `FormaAvatar` fällt bei einem Foto, das nicht geladen werden kann, auf Icon bzw. Initialen zurück und rechnet bei unbegrenzter Breite keine unendliche Icon-Größe mehr aus.
- Forma Settings: Nach einer Einzeländerung wird kein Preset mehr fälschlich als aktiv markiert, ungültiges JSON beim Import wird gezielt abgefangen, und die Klingelton-Zeile stürzt bei unbekanntem Wert nicht mehr ab.
- `FormaSelectListItem`: Der Text „Option auswählen“ ist jetzt die Klick-Beschriftung der Zeile statt Beschreibung des Pfeil-Icons, das TalkBack bei jeder Zeile gleich vorlas.
- `FormaSectionHeader` ist für TalkBack als Überschrift markiert, und lange Titel verdrängen `trailingContent` nicht mehr.
- `FormaApplyDialogBlurBehind` stellt Dim-Wert, Blur-Radius und Blur-Flag des Fensters beim Schließen wieder her (relevant, wenn das Activity-Fenster als Fallback dient).
- `FormaDatePickerDialog` zeigt ohne `initialDate` den lokalen heutigen Tag (rund um Mitternacht war es der UTC-Tag), meldet ein ungültiges `dateFormat` sofort statt erst beim Bestätigen und verschluckt nur noch Parse-Fehler von `initialDate`.
- `FormaPreviewTile` hebt den Titel der ausgewählten Kachel mit dem betonten Textstil hervor; beide Zweige verwendeten zuvor denselben Stil.
- `FormaListItem` setzt die „ausgewählt“-Semantik nur noch bei auswählbaren oder ausgewählten Items; bisher meldete TalkBack jede Zeile als „nicht ausgewählt“.
- `FormaListItem` mit `enabled = false` dimmt Überschrift und Beschreibung und meldet sich als deaktiviert (TalkBack).
- `FormaListItem` verwendet `onSurface` als Textfarbe, wenn keine umgebende Surface eine Inhaltsfarbe setzt; im Dark-Modus war der Text zuvor schwarz auf dunkler Karte.
- Drag-and-Drop-Zustände (`rememberGridDragDropState`, `rememberRowDragDropState`, `rememberColumnDragDropState`) verwenden stets den aktuellen `onMove`; Treffertests am Elementrand sind nicht mehr doppelt belegt.
- `FormaSwipeToActionBox` ruft stets die aktuellen `onSwipeLeft`/`onSwipeRight` auf, und ein laufendes Zurückschnappen kollidiert nicht mehr mit einer neuen Wischgeste.
- `FormaWavySlider` animiert die Welle nur noch, solange sie sichtbar ist (kein Dauer-Redraw im Leerlauf), und ruft stets den aktuellen `onValueChange` auf.
- `FormaAlphabetSideBar` stürzt bei leerem `alphabet` nicht mehr ab und ruft stets die aktuellen Callbacks auf.
- Forma Settings: Gruppen im Katalog und im Theme-Tab nutzen `item { }` und werden dadurch mit Karte, Rahmen bzw. Divider gerendert.
- `FormaBottomSheet`: Aktionen mit `dismissOnClick` schließen das Sheet jetzt; bisher wurde das Flag ignoriert.
- `FormaDialog`, `FormaConfirmationDialog` und `FormaSelectionDialog` rufen `onDismissRequest` beim Schließen per Scrim, Schließen-Button oder Abbrechen nur noch einmal statt zweimal auf.
- Forma Settings: Eine verspätet geladene Konfiguration überschreibt keine Nutzeränderung mehr, und Änderungen erreichen den Provider in der richtigen Reihenfolge.
- `rememberSharedFormaConfig` führt Abfragen nacheinander aus; eine langsame ältere Abfrage überschreibt kein neueres Ergebnis mehr. Ein geänderter `fallback` wird übernommen.
- Der Theme-Provider lehnt Konfigurationen mit unzulässiger `cardRoundness` (außerhalb 5–32) oder `fontScale` (außerhalb 0,5–2,0) ab.
- Konfigurations-JSON mit unbekannten Feldern oder Enum-Werten (neuere Forma-Version) wird nicht mehr abgelehnt; unbekannte Werte fallen auf den Default zurück.
- Die gewählte Palette (`paletteStyle`) wird jetzt auch mit eigener Seed-Farbe angewendet.
- Reines Weiß (`0xFFFFFFFF`) als eigene Seed-Farbe wird nicht mehr als „nicht gesetzt“ behandelt.

### Deprecated

- `CUSTOM_PRIMARY_COLOR_UNSET`: stattdessen `customSeedColor == null` verwenden.
