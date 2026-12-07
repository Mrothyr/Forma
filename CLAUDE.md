# CLAUDE.md — Forma

Build: `./gradlew assembleDebug`
Screenshot tests: `./gradlew :forma-components:verifyRoborazziDebug`
Sample app: `./gradlew :sample:assembleDebug`

Module chain: `forma-core → forma-theme → forma-components → forma-screens`
              `forma-core + forma-theme → forma-provider`

forma-core is pure Kotlin — no Compose imports.
