# AGENTS.md — Forma

Anleitung für KI-Assistenten (Claude Code, Codex, Copilot, Cursor u. a.).
Diese Datei ist die **einzige Quelle** für Agenten-Anweisungen; werkzeugspezifische
Dateien (z. B. `CLAUDE.md`) verweisen nur hierher.

## Weiterführende Dokumente

| Datei | Inhalt | Verbindlichkeit |
|-------|--------|-----------------|
| [STYLEGUIDE.md](STYLEGUIDE.md) | Arbeitsweise, Code-Stil, Git/Commits, Doku-Sprache, Verbote | **verbindlich** — vor jeder Änderung lesen |
| [FORMA.md](FORMA.md) | Vision, Phasen, Modulstruktur, Komponenten-Inventar, Design-Prinzipien | Kontext |

Regeln aus `STYLEGUIDE.md` werden hier nicht wiederholt.

## Projekt in einem Satz

Forma ist ein geräteweites Design-System für Android (Jetpack Compose, Material 3
Expressive): Eine geteilte `FormaConfig` steuert das Aussehen aller Forma-Apps.

## Befehle

```bash
./gradlew assembleDebug                                 # Build aller Module
./gradlew :sample:assembleDebug                         # Sample-App (Forma Settings)
./gradlew :forma-components:verifyRoborazziDebug        # Screenshot-Tests prüfen
./gradlew :forma-components:compareRoborazziDebug       # Vergleichsreport (wie CI)
./gradlew :forma-components:recordRoborazziDebug        # Referenz-Screenshots neu aufnehmen
./gradlew dokkaGenerate                                 # API-Doku
```

Voraussetzung: JDK 17 (wie CI, siehe `.github/workflows/build.yaml`).

## Modulstruktur

```
forma-core → forma-theme → forma-components → forma-screens
forma-core + forma-theme → forma-provider
sample  (Forma Settings: Demo-App + Host des FormaThemeProvider)
```

Paket-Root: `net.meekorah.forma`. Quellcode unter `<modul>/src/main/kotlin`.

## Harte Regeln

- **`forma-core` ist reines Kotlin** — keine Compose- oder Android-UI-Imports.
- Abhängigkeiten nur in Pfeilrichtung oben; keine Rückwärts- oder Querverweise.
- **Primitive-Hierarchie in `forma-components`:** Komponenten nutzen intern
  `FormaDesign`, `FormaText` und `FormaIcon` statt `MaterialTheme`, `Text` und
  `Icon`. M3 wird nur in diesen Bridge-Primitiven und in direkten
  Komponenten-Delegates (Button, TextField, Scaffold …) referenziert.
- Layout-Werte (Abstände, Rahmen, Elevation, Input-Stil) kommen aus der Config
  bzw. den Composition Locals (z. B. `FormaSpacing`, `LocalFormaFrameStyle`),
  nicht hartkodiert.
- Öffentliche APIs brauchen KDoc. Inkompatible Import-Änderungen über
  `@Deprecated`-Typealiases abfedern.
- Versionen nur in `gradle/libs.versions.toml` pflegen.

## Screenshot-Tests

- Tests liegen in `forma-components/src/test/kotlin`, Basis: `FormaScreenshotTestBase`.
- Referenzbilder: `forma-components/src/test/screenshots/`.
- Visuelle Änderung an einer Komponente → Screenshots neu aufnehmen und die
  geänderten PNGs im selben Commit einchecken. Unbeabsichtigte Diffs nicht
  „wegrecorden“, sondern Ursache klären.
- Neue Komponente → passenden Screenshot-Test ergänzen.

## Abschluss einer Aufgabe

1. `./gradlew assembleDebug` läuft durch.
2. Bei UI-Änderungen: `verifyRoborazziDebug` grün oder Screenshots bewusst aktualisiert.
3. `FORMA.md` (Komponenten-Inventar) mitpflegen, wenn Komponenten hinzukommen oder entfallen.
4. Kurzer Bericht gemäß `STYLEGUIDE.md` §0.8.
