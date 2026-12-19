# Contributing to LAWNCHER

Welcome! The codebase is structured to be modular, straightforward to modify, and verified quickly via Robolectric JVM tests without needing a physical device or emulator.

## Workflow

1. Create a focused branch off `main`.
2. Keep UI state inside `LauncherViewModel` (`StateFlow<LauncherUiState>`) backed by Jetpack DataStore (`SettingsRepository`) or Room (`RapidsDatabase`).
3. Keep home-screen and drawer composables strictly declarative, using `MaterialTheme.colorScheme`, edge-to-edge `WindowInsets`, `48.dp` touch targets, and explicit `testTag(...)` modifiers on primary controls.
4. Before committing or pushing:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```

## Customizing & Contributing Themes

Themes live in `ThemeJsonCodec.kt` as deterministic `ModularTheme` configs and can also be uploaded directly into the running app via `.json` files or HTTPS URLs in **Settings & Customize -> Themes**.

See [`ai-tools/theme-schema.json`](ai-tools/theme-schema.json) for the full JSON schema accepted by `ThemeJsonCodec.decode(...)`.
