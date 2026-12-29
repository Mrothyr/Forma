# Forma

Forma ist ein geräteweites Design-System für Android auf Basis von Jetpack Compose und
Material 3 Expressive. Eine geteilte Konfiguration (`FormaConfig`) steuert Palette, Dichte,
Formen, Schrift und Rahmenstil aller Forma-Apps auf dem Gerät: Der Nutzer stellt es einmal ein,
alle Apps folgen.

## Module

| Modul | Inhalt |
|-------|--------|
| `forma-core` | Konfiguration, Defaults, Presets, JSON-Serialisierung (ohne UI-Code) |
| `forma-theme` | `FormaTheme`, Farben, Formen, Typografie, Bewegung |
| `forma-components` | UI-Komponenten (Listen, Dialoge, Buttons, Avatare, …) |
| `forma-screens` | Screen-Vorlagen (`FormaListScreen`, `FormaDetailScreen`) |
| `forma-provider` | `ContentProvider` und Client, über den Apps die gemeinsame Konfiguration beziehen |
| `sample` | „Forma Settings“: Demo-App, Katalog der Komponenten und Host des Providers |

## Voraussetzungen

- JDK 17
- Android SDK mit Compile-SDK 37; `minSdk` 31

## Bauen und prüfen

```bash
./gradlew assembleDebug                            # alle Module und die Sample-App
./gradlew :forma-components:verifyRoborazziDebug   # Screenshot- und Logik-Tests der Komponenten
./gradlew dokkaGenerate                            # API-Dokumentation
```

## Verwendung

```kotlin
@Composable
fun MyAppTheme(content: @Composable () -> Unit) {
    val config = rememberSharedFormaConfig()   // gemeinsame Konfiguration, sonst FormaDefaults
    FormaTheme(config = config, content = content)
}
```

## Weitere Dokumente

- [FORMA.md](FORMA.md): Vision, Phasen, Modulstruktur, Komponenten-Inventar, offene Themen
- [CHANGELOG.md](CHANGELOG.md): Änderungen je Version
- [API-KONSISTENZ.md](API-KONSISTENZ.md): geplante API-Bereinigung für `2.0.0`
- [AGENTS.md](AGENTS.md) und [STYLEGUIDE.md](STYLEGUIDE.md): Regeln für die Arbeit am Code

## Lizenz

BSD-3-Clause, siehe [LICENSE](LICENSE).
