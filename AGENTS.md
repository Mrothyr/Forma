# AGENTS.md — Forma

Anleitung für KI-Assistenten (Claude Code, Codex, Copilot, Cursor u. a.).
Diese Datei ist die **einzige Quelle** für Agenten-Anweisungen; werkzeugspezifische
Dateien (z. B. `CLAUDE.md`) verweisen nur hierher.

## Styleguide (verbindlich)

Für jeden Code, den du in diesem Projekt schreibst oder änderst, gilt `STYLEGUIDE.md`.
Lies die Datei vollständig, bevor du mit einer Aufgabe beginnst, und halte dich daran.

Kurzfassung der wichtigsten Regeln:
- Minimaler Diff: nur ändern, was die Aufgabe verlangt. Keine neuen Abhängigkeiten, Refactorings oder Paketierung ohne Rückfrage.
- Systemspezifisches erst abklären, dann gekapselt umsetzen.
- Code, Kommentare und Docstrings auf Englisch; Dokumentation, CHANGELOG und Commit-Beschreibungen auf Deutsch.
- Jede Änderung ein eigener Commit nach Conventional Commits (Schlüsselwörter englisch).
- Versionierung nach SemVer, CHANGELOG.md nach Keep a Changelog pflegen.
- Am Ende berichten: was geändert wurde, was offen oder ungetestet ist.

Wenn projektspezifische Regeln in dieser AGENTS.md vom Styleguide abweichen, gelten die Regeln dieser Datei.

## Weiterführende Dokumente

- [FORMA.md](FORMA.md): Vision, Phasen, Modulstruktur, Komponenten-Inventar, Design-Prinzipien und
  **Offene Themen** (bekannte Lücken, geplante Arbeit).
- [CHANGELOG.md](CHANGELOG.md): nutzerrelevante Änderungen (Keep a Changelog).
- [API-KONSISTENZ.md](API-KONSISTENZ.md): geplante inkompatible API-Bereinigung (`2.0.0`) mit getroffenen Entscheidungen.

## Projekt in einem Satz

Forma ist ein geräteweites Design-System für Android (Jetpack Compose, Material 3
Expressive): Eine geteilte `FormaConfig` steuert das Aussehen aller Forma-Apps.

## Befehle

```bash
./gradlew assembleDebug                                 # Build aller Module
./gradlew :sample:assembleDebug                         # Sample-App (Forma Settings)
./gradlew :forma-core:testDebugUnitTest :forma-theme:testDebugUnitTest :forma-provider:testDebugUnitTest   # Logik-Tests
./gradlew :sample:testDebugUnitTest                     # Smoke-Test: alle Tabs der Sample-App komponieren
./gradlew :forma-components:verifyRoborazziDebug        # Screenshot- und Logik-Tests prüfen
./gradlew :forma-components:compareRoborazziDebug       # Vergleichsreport (wie CI)
./gradlew :forma-components:recordRoborazziDebug        # Referenz-Screenshots neu aufnehmen
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest # Macrobenchmark (Startzeit, Scroll-Ruckeln); braucht ein echtes Gerät
./gradlew dokkaGenerate                                 # API-Doku
bash scripts/check-app-material-imports.sh              # App-Module ohne direkte Material-Importe (läuft auch in der CI)
```

Voraussetzung: JDK 17 (wie CI, siehe `.github/workflows/build.yaml`).

## Modulstruktur

```
forma-core → forma-theme → forma-components → forma-screens
forma-core → forma-provider
sample  (Forma Settings: Demo-App + Host des FormaThemeProvider)
macrobenchmark  (misst die Sample-App im Build-Typ `benchmark`; kein Teil der Bibliothek)
```

Paket-Root: `net.meekorah.forma`. Quellcode unter `<modul>/src/main/kotlin`.

## Harte Regeln

- **`forma-core` ist UI-frei** — keine Compose- oder Android-UI-Imports (technisch ein Android-Library-Modul).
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
- Abhängigkeitsversionen nur in `gradle/libs.versions.toml` pflegen; die Forma-Version nur in
  `gradle.properties` (`formaVersion`), alles andere leitet sich daraus ab.
- Texte, die der Nutzer sieht oder TalkBack vorliest, kommen aus `strings.xml`
  (`forma-components/src/main/res`), mit Englisch (`values`) und Deutsch (`values-de`).

## Screenshot-Tests

- Tests liegen in `forma-components/src/test/kotlin`, Basis: `FormaScreenshotTestBase`.
- Referenzbilder: `forma-components/src/test/screenshots/`. Sie sind **unter Linux gerendert**
  (Schrift und Kantenglättung unterscheiden sich je Betriebssystem, die CI läuft auf ubuntu).
- Aufnehmen: GitHub Actions → „Record Screenshots“ → Run workflow auf dem Branch der Änderung;
  der Job committet die neuen PNGs. Lokal unter Windows aufgenommene Bilder **nicht einchecken**
  (`recordRoborazziDebug` lokal nur zum Ansehen); `verifyRoborazziDebug` meldet unter Windows daher
  Abweichungen, die keine Fehler sind. Unter Linux/WSL gilt `verifyRoborazziDebug` wie in der CI.
- Visuelle Änderung an einer Komponente → Workflow „Record Screenshots“ starten und das Ergebnis
  ansehen. Unbeabsichtigte Diffs nicht „wegrecorden“, sondern Ursache klären.
- Neue Komponente → passenden Screenshot-Test ergänzen.
- Reine Logik (Konfiguration, Farbmathematik, Helfer) bekommt JUnit-Tests im jeweiligen Modul
  (`<modul>/src/test/kotlin`).

## Abschluss einer Aufgabe

1. `./gradlew assembleDebug` läuft durch.
2. Bei UI-Änderungen: Screenshots über den Workflow „Record Screenshots“ (Linux) aktualisiert und angesehen;
   die Logik- und Verhaltenstests laufen auch lokal.
3. `FORMA.md` (Komponenten-Inventar) mitpflegen, wenn Komponenten hinzukommen oder entfallen;
   Abschnitt „Open Topics“ aktualisieren, wenn Lücken geschlossen werden oder neue auffallen.
4. `CHANGELOG.md` unter `[Unreleased]` ergänzen (Einträge auf Deutsch, Wirkung für Nutzer).
5. Kurzer Bericht gemäß `STYLEGUIDE.md` §0.8.
