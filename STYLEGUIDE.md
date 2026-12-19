# STYLEGUIDE.md

Verbindliche Regeln für jeden Code, den du (Agent) in diesem Projekt schreibst oder änderst.
Ziel: einfacher, lesbarer, wartbarer Code. Im Zweifel gilt: **langweilig schlägt clever.**

---

## 0. Arbeitsweise (wichtiger als alles Folgende)

1. **Erst verstehen, dann ändern.** Lies den vorhandenen Code, bevor du etwas schreibst. Übernimm seinen Stil, seine Struktur und seine Namenskonventionen.
2. **Minimaler Diff.** Ändere nur, was für die Aufgabe nötig ist. Keine ungefragten Refactorings, Umbenennungen, Formatierungswellen oder „Verbesserungen nebenbei“.
3. **Keine neuen Abhängigkeiten** ohne Rückfrage. Standardbibliothek zuerst.
4. **Keine neuen Dateien, Ordner oder Abstraktionsschichten** ohne guten Grund. Wenn doch: kurz begründen.
5. **Nicht raten.** Wenn Anforderungen unklar sind oder es mehrere sinnvolle Wege gibt: fragen statt erfinden.
6. **Nichts stillschweigend löschen.** Wenn du Code entfernst, sag es.
7. **Nackter Code, keine Paketierung.** Entwickelt wird der Code selbst. Paketierung (Debian-Pakete, Container-Images, Installer, PyPI, APK-Signierung, Release-Pipelines) ist eine eigenständige Aufgabe und wird nur umgesetzt, wenn sie ausdrücklich beauftragt ist.
8. **Am Ende kurz berichten:** Was wurde geändert, warum, und was ist offen oder ungetestet.

---

## 1. Grundprinzipien

- **KISS:** Die einfachste Lösung, die die Anforderung erfüllt.
- **YAGNI:** Nichts „für später“ bauen. Keine Konfigurierbarkeit, Plugin-Systeme oder Generics auf Vorrat.
- **DRY mit Augenmaß:** Echte Duplikation von Logik vermeiden. Zwei ähnliche Zeilen sind besser als eine erzwungene Abstraktion.
- **Explizit statt implizit:** Keine Magie, keine versteckten Seiteneffekte, kein Metaprogramming ohne Not.
- **Fail fast and loud:** Fehler früh erkennen und klar melden. Niemals Fehler verschlucken.
- **Prinzip der geringsten Überraschung:** Eine Funktion tut genau das, was ihr Name sagt.
- **Portabilität:** Code soll möglichst plattformunabhängig laufen (siehe Abschnitt 2a).

---

## 2a. Portabilität und systemspezifische Aspekte

- **Ziel ist portabler Code.** Bevorzuge Standardbibliothek, POSIX-konforme Mittel und plattformneutrale APIs.
- **Systemspezifisches erst klären, dann umsetzen.** Wenn eine Lösung von Betriebssystem, Distribution, Shell, Pfaden, Init-System, Paketmanager, Hardware oder lokaler Infrastruktur abhängt: das benennen und mit mir abklären, bevor du es einbaust.
- **Systemspezifisches kapseln.** Plattformabhängige Teile gehören in klar abgegrenzte Funktionen, Module oder Adapter mit neutraler Schnittstelle (z. B. `get_config_dir()` statt verstreuter `/etc/...`-Pfade). Der Rest des Codes kennt nur die Schnittstelle.
- **Keine hartkodierten Systemannahmen:** Pfade, Hostnamen, Benutzer, Ports und Kommandos mit Plattformbezug kommen aus Konfiguration oder einer zentralen Stelle.
- **Annahmen dokumentieren:** Was nachweislich nur auf bestimmten Systemen läuft, steht im Kopfkommentar bzw. in der README unter „Voraussetzungen“.
- Externe Programme vor der Nutzung prüfen (`command -v`, `shutil.which`) und bei Fehlen mit klarer Meldung abbrechen.

---

## 2. Struktur und Lesbarkeit

- **Funktionen:** eine Aufgabe pro Funktion. Faustregel: bis ca. 40 Zeilen. Wenn die Beschreibung ein „und“ braucht, aufteilen.
- **Verschachtelung:** maximal 3 Ebenen. Guard Clauses / Early Return statt `if`-Pyramiden.
- **Namen:** sprechend und vollständig (`retry_count`, nicht `rc`). Booleans als Frage (`is_valid`, `has_access`). Funktionen als Verb (`load_config`).
- **Keine magischen Werte:** Konstanten mit Namen, gesammelt am Dateianfang.
- **Konfiguration** kommt aus Umgebungsvariablen oder einer Config-Datei, nicht hartkodiert.
- **Reihenfolge in Dateien:** Imports → Konstanten → Hilfsfunktionen → Hauptlogik → Einstiegspunkt.
- **Kommentare** erklären das *Warum*, nicht das *Was*. Keine auskommentierten Codeblöcke. Keine Kommentare wie `# Schleife über Liste`.

---

## 3. Fehlerbehandlung und Logging

- Fange nur Fehler ab, die du **sinnvoll behandeln** kannst. Kein nacktes `except:` / `catch (e: Exception)` ohne Grund.
- Fehlermeldungen enthalten Kontext: *was* ist schiefgegangen und *womit* (Datei, Host, ID).
- Exit-Codes bei Skripten: `0` = Erfolg, `≠0` = Fehler. Fehlerausgaben gehen nach **stderr**.
- Logging statt `print` in allem, was länger als ein Wegwerfskript lebt. Log-Level bewusst wählen.
- **Keine Secrets** in Logs, Fehlermeldungen, Code oder Git. Secrets kommen aus der Umgebung oder einem Secret Store.

---

## 4. Sicherheit und Betrieb

- Eingaben von außen (Argumente, Dateien, HTTP, Umgebung) immer validieren.
- Keine Shell-Strings aus Variablen zusammenbauen (`eval`, `shell=True`, String-SQL). Parameter als Liste bzw. Prepared Statements.
- Skripte sind **idempotent**: zweimal laufen lassen darf nichts kaputtmachen.
- Destruktive Aktionen (löschen, überschreiben, Dienste neu starten) nur mit klarer Absicht, möglichst mit `--dry-run`-Option.
- Temporäre Dateien über `mktemp` / `tempfile`, mit Aufräumen.

---

## 5. Sprachspezifisch

### Bash

- Shebang: `#!/usr/bin/env bash`, danach `set -euo pipefail`.
- Code muss **ShellCheck-sauber** sein.
- Variablen immer quoten: `"$var"`, `"${array[@]}"`.
- `local` für Variablen in Funktionen. Globale Konstanten in `UPPER_CASE` und `readonly`.
- `[[ … ]]` statt `[ … ]`, `$(…)` statt Backticks.
- Logik in Funktionen, am Ende `main "$@"`.
- Aufräumen per `trap cleanup EXIT`.
- Ab ca. 150 Zeilen oder bei komplexer Datenverarbeitung (JSON, Arrays von Objekten): **Python statt Bash** vorschlagen.

### Python

- Python 3, Stil nach **PEP 8**, formatiert mit `ruff format`, gelintet mit `ruff check`.
- **Type Hints** für alle Funktionssignaturen.
- `pathlib` statt `os.path`, f-Strings statt `%`/`.format()`.
- `if __name__ == "__main__": main()` als Einstiegspunkt.
- CLI-Argumente mit `argparse` (Standardbibliothek), keine zusätzliche CLI-Bibliothek ohne Rückfrage.
- `subprocess.run([...], check=True)` statt `os.system` oder `shell=True`.
- Datenstrukturen mit `dataclass` statt verschachtelter Dicts, sobald die Struktur feststeht.
- Abhängigkeiten in einer `requirements.txt` mit gepinnten Versionen (bzw. in der Form, die das Projekt bereits nutzt). Paketierungs-Metadaten (`pyproject.toml` mit Build-Backend, Entry Points usw.) gehören zur Paketierung und entstehen nur auf Auftrag.

### Kotlin / Android

- Offizielle Kotlin Coding Conventions, formatiert mit `ktlint`.
- `val` vor `var`, unveränderliche Collections bevorzugen.
- Null-Safety ernst nehmen: kein `!!` ohne Kommentar, warum es sicher ist.
- Bestehende Architektur und Bibliotheken des Projekts beibehalten. Keine neuen Frameworks (DI, Navigation, Netzwerk) einführen.
- UI-Logik aus Activities/Composables heraus in ViewModels bzw. eigene Klassen.
- Texte in `strings.xml` (Übersetzbarkeit), nicht hartkodiert.
- Keine Google-Play-Services-Abhängigkeiten (Zielplattform u. a. GrapheneOS ohne Play).

### YAML / GitOps / CI

- Muss `yamllint`-sauber sein. 2 Leerzeichen Einrückung.
- Deklarativ statt Logik: so wenig Templating und Bedingungen wie möglich.
- Image-Tags und Versionen pinnen, kein `latest`.
- In GitLab CI: wiederverwendbare Teile per `extends` / Anchors statt Copy-Paste. Jobs klein und eindeutig benannt.
- Keine Secrets in Repos. CI-Variablen bzw. Secret Store nutzen.

---

## 6. Tests und Prüfung

- Vor dem Abschluss: Linter/Formatter der jeweiligen Sprache laufen lassen (soweit verfügbar).
- Für nicht-triviale Logik mindestens einen einfachen Test oder ein nachvollziehbares Prüfbeispiel.
- Wenn du etwas nicht testen konntest: **explizit sagen**, statt Erfolg zu behaupten.

---

## 7. Git und Versionierung

- **Jede Änderung ist ein eigener Commit.** Eine Funktion, ein Fix, ein Refactoring = ein Commit. Drei implementierte Funktionen ergeben drei Commits, nicht einen Sammel-Commit.
  - Committe nach jeder abgeschlossenen Änderung, bevor du mit der nächsten beginnst.
  - Jeder Commit ist für sich lauffähig und ergibt einen sinnvollen Zustand.
  - Zusammengehöriges bleibt zusammen: Code, zugehöriger Test, Doku- und CHANGELOG-Eintrag derselben Änderung gehören in denselben Commit.
  - Keine Mischformen wie „Feature plus nebenbei Formatierung“. Unvermeidbare Begleitänderungen bekommen einen eigenen Commit.
- **Commit-Messages folgen [Conventional Commits](https://www.conventionalcommits.org/de/)**, auch wenn aktuell kein Tooling darauf aufsetzt:
  ```
  <type>(<scope>): <Beschreibung>

  [optionaler Body]

  [optionale Footer]
  ```
  - **Schlüsselwörter bleiben englisch:** `type` (`feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`), `scope` sowie Footer-Tokens wie `BREAKING CHANGE:` und `Refs:`.
  - **Beschreibung, Body und Footer-Inhalte auf Deutsch** (Commit-Messages sind Dokumentation, siehe Abschnitt 8).
  - Beschreibung kurz und konkret, ohne Punkt am Ende, z. B. `fix(backup): Wiederholungslogik bei Timeout korrigiert`.
  - Inkompatible Änderungen mit `!` nach Typ/Scope (`feat(api)!: …`) und/oder Footer `BREAKING CHANGE: <Erklärung>`.
  - Der Typ passt zur SemVer-Stufe: `fix` → PATCH, `feat` → MINOR, `!`/`BREAKING CHANGE` → MAJOR.
- Keine generierten Dateien, Build-Artefakte, `.env`-Dateien oder Secrets committen.
- **Versionierung nach [Semantic Versioning](https://semver.org/lang/de/)** (`MAJOR.MINOR.PATCH`):
  - `MAJOR` bei inkompatiblen Änderungen (Aufrufparameter, Konfigurationsformat, Ausgabeformat, API),
  - `MINOR` bei neuen, abwärtskompatiblen Funktionen,
  - `PATCH` bei abwärtskompatiblen Fehlerbehebungen.
- Die Version steht an **genau einer Stelle** im Code (z. B. `VERSION="1.2.0"` / `__version__ = "1.2.0"`) und ist über `--version` abrufbar, wo sinnvoll.
- Bei Änderungen schlägst du die passende Versionsstufe vor und begründest sie kurz. Git-Tags im Format `vX.Y.Z`.
- **Changelog wird geführt:** `CHANGELOG.md` im Projektwurzelverzeichnis, aufgebaut nach [Keep a Changelog](https://keepachangelog.com/de/), auf Deutsch.
  - Jede nutzerrelevante Änderung kommt sofort unter `## [Unreleased]`, gruppiert nach `Added`, `Changed`, `Deprecated`, `Removed`, `Fixed`, `Security` (Rubriken englisch, Einträge deutsch).
  - Beim Release wird `[Unreleased]` zur neuen Version mit Datum (`## [1.3.0] - 2026-12-19`), passend zum Git-Tag.
  - Einträge beschreiben die Wirkung für Nutzer, nicht die Commit-Historie.
  - Inkompatible Änderungen (MAJOR) werden deutlich markiert, mit Hinweis zur Migration.

---

## 8. Dokumentation

- **Sprache der Dokumentation: Deutsch**, sofern im Projekt nicht anders festgelegt. Gilt für README, CHANGELOG, Commit-Messages, Bedienhinweise und Hilfetexte.
- **Schlüsselwörter von Konventionen bleiben englisch** (z. B. Conventional-Commits-Typen, Keep-a-Changelog-Struktur wie `[Unreleased]` und `Added`/`Fixed`, Markdown-/YAML-Schlüssel).
- **Sprache im Code: Englisch.** Gilt für Bezeichner (Variablen, Funktionen, Klassen), Code-Kommentare und Docstrings.
- Jedes Skript/Tool hat oben einen kurzen Kopfkommentar (englisch): Zweck, Aufruf, wichtige Umgebungsvariablen, Voraussetzungen.
- Neue Tools bekommen eine knappe `README.md`: Was, Voraussetzungen, Beispielaufruf.
- Doku wird beim Ändern des Codes mitgepflegt.

---

## 9. Verboten ohne ausdrückliche Rückfrage

- Neue Abhängigkeiten, Frameworks oder Build-Tools
- Paketierung jeder Art (Pakete, Container-Images, Installer, Release-Artefakte)
- Systemspezifische Lösungen, die nicht gekapselt oder nicht abgeklärt sind
- Großflächige Refactorings oder Umbenennungen
- Änderungen an Formatierung/Struktur unbeteiligter Dateien
- Löschen von Dateien oder Funktionalität
- Änderungen an CI/CD-Pipelines, Deployment- oder Sicherheitskonfiguration, wenn die Aufgabe das nicht verlangt
- „Clevere“ Einzeiler, Metaprogramming, eigene Mini-Frameworks