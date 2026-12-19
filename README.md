# LAWNCHER

A calm, wallpaper-first Android launcher engineered in native Kotlin and Jetpack Compose with Material Design 3, smooth gesture navigation, dynamic A–Z app indexing, swappable home wallpaper widget slots, and an extensible JSON theme engine.

- **Official Website**: [Launch LAWNCHER Website](https://san22112927-lawncher.editor.wix.com/edit/od-mobile/871088ff-54c9-414a-bde5-6d6cfa9d90fa?metaSiteId=28a6735c-e7d9-414a-bde5-6d6cfa9d90fa&scFlow=regular&actionContext=Prompt+Page&referralInfo=dashboard-setup&http_referrer=https%3A%2F%2Fmanage.wix.com%2Fdashboard%2F28a6735c-e7d9-414a-bde5-6d6cfa9d90fa%2Fsetup%3Fref%3Dchat_domain&aiSiteCreation=true&siteData=eyJidXNpbmVzc190ZXJtIjoiUHJvZHVjdCBMYW5kaW5nIFBhZ2UiLCJzaXRlX25hbWUiOiJMQVdOQ0hFUiIsInNpdGVfZGVzY3JpcHRpb24iOiIiLCJwaG90b190aGVtZSI6IiIsInRvbmVfb2Zfdm9pY2UiOiIiLCJpbnN0YWxsZWRfYXBwcyI6WyIyMjVkZDkxMi03ZGVhLTQ3MzgtODY4OC00YjhjNjk1NWZmYzIiLCIxOTYxNzVjYS0wYzFlLTQxZWMtOWY5YS1jZWFmZGE0NWIyYmQiLCIzMzNiNDU2ZS1kZDQ4LTRkNmItYjMyYi05ZmQ0OGQ3NGUxNjMiLCJkZWIxOGVmMS1lMGM2LTQ2NjgtYTdiYy00YTEzNzg1ZWI1YjciLCIyMTUyMzhlYi1yMmE1LTRjMzYtOWU3Yi1lN2MwODAyNWUwNGUiLCIxNGJjZGVkNy0wMDY2LTdjMzUtMTRkNy00NjZjYjNmMDkxMDMiLCIxMzgwYjcwMy1jZTgxLWZmMDUtZjExNS0zOTU3MWQ5NGRmY2QiXX0&lang=en)
- **Repository**: [github.com/san22112927-crypto/Lawn](https://github.com/san22112927-crypto/Lawn)

## Core Experience

- **15 Ready-Made UI Surfaces**: Instant 1-tap frontend shells including **PlayStation 5 Hub**, **Xbox Series Blades**, **Steam Deck Setup**, **Monolith Noir**, **Swiss Daylight Light**, **Nothing OS Glyph**, **Frosted Glass Bento**, **Japandi Warm Paper**, **Retro CRT Terminal**, **Desktop Stage & Dock**, **Cyberpunk Netrunner**, **Metro Live Tiles**, **E-Ink Digital Paper**, **Cinema Spotlight**, and **Wallpaper Minimal**—with live JSON export/upload/URL sharing.
- **100 Clock Styles & Orientations**: 100 distinct analog, mechanical split-flap, nixie/LED, telemetry HUD, orbital astronomy, console pill, and editorial clocks with **Horizontal, Vertical, Tilted, and Stacked** orientations.
- **Wallpaper-First Home & Full A–Z Strip**: Launches onto your full-bleed F1 Paddock scene (or custom / live wallpaper) with depth-aware typography clocks, all **26 A–Z index letters** along the main screen edge, no forced dock, and no accidental long-press home popups.
- **Clean A–Z App List (Right Edge Swipe / Scrub)**: Smooth single-column alphabetical list without any search bar clutter, no redundant headers or `'X'` close buttons, and **Safety & Wellbeing** + **Settings & Customize** grouped natively inside the **`S`** block.
- **Vertical Left Widgets & App Clusters (Left Edge Swipe)**: Scroll infinitely vertically down a crisp feed featuring accessible **App Cluster** widgets alongside your placed Android `AppWidget`s and custom tiles, with non-overlapping header buttons (`+ Add`, `Edit`, `Close`). **Swiping horizontally left** anywhere on the panel returns immediately to your main wallpaper screen.
- **Swipable Main-Screen Wallpaper Widgets**: Widgets placed on the main wallpaper stack cleanly so swiping left or right directly on the widget cycles to the next widget in-place.
- **134+ Themes & 105+ Local Fonts**: Includes **Console & UI Surfaces**, **Pinterest Curated**, **Niagara Minimal**, **Swiss Daylight**, and **Designer Systems** powered by **105 locally bundled Google Fonts**.
- **Clean Privacy & Zero Protected Permissions**: On-device local usage telemetry and mindful launch gating with no `PACKAGE_USAGE_STATS`, `BIND_APPWIDGET`, or `REQUEST_DELETE_PACKAGES` permission prompts.
- **Direct Floating `+` Quick Launch**: One customizable bottom-right `+` trigger supporting single tap, double tap, triple tap, long press, and 4-way directional swipes that launch **straight into your chosen app or system tool** with zero intermediate menus.
- **Per-App Customization & Online Imports**: Override any app icon from local photos, Play Store icon packs, HTTP/HTTPS PNG/JPG/WebP URLs, doodles, or shapes; upload custom `.json` theme or UI surface files or import theme URLs directly inside **Customize -> Grid Studio**.
- **Privacy, Wellbeing & Internet Integration**: `$1` unistroke Secret Gesture vault, Biometric App Lock, Usage Breaker mindful launch pauses, Zen Mode, inline Notification Summaries, GitHub release checking, and an in-app Official Website launcher.

## Project Structure

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── data/          # Room DB, DataStore prefs, Theme JSON codec, Media/Notif/Apps repos
│       │   │   ├── gesture/       # $1 unistroke recognizer
│       │   │   ├── model/         # Settings, themes, widget & app models
│       │   │   ├── security/      # Biometric lock, Usage Breaker, Zen Mode
│       │   │   ├── ui/            # Jetpack Compose screens, studios & components
│       │   │   ├── util/          # Website & GitHub URLs
│       │   │   ├── viewmodel/     # StateFlow MVVM LauncherViewModel
│       │   │   └── widget/        # Android AppWidgetHost + widget storage
│       │   └── res/               # Adaptive icons, bundled F1 wallpaper, logo & strings
│       └── test/                  # Robolectric + Compose UI unit tests
├── ai-tools/                      # Cross-AI manifests (Gemini, ChatGPT, Codex, Claude)
├── ARCHITECTURE.md
└── CONTRIBUTING.md
```

## Build & Verify

- **Toolchain**: JDK 17, Android Gradle Plugin 9.1.1, Kotlin, Jetpack Compose, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`.
- **Run Unit & Robolectric Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- **Build Debug APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Artifact path: `app/build/outputs/apk/debug/app-debug.apk`
- **Build Release APK**: Set `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables, then run:
  ```bash
  ./gradlew :app:assembleRelease
  ```

## AI Assistant Tooling (`ai-tools/`)

To work smoothly across **Gemini**, **ChatGPT Actions**, **OpenAI Codex**, and **Claude MCP**, the `ai-tools/` directory provides validated OpenAPI 3.1 specs, MCP tool definitions, and a JSON Schema describing valid `LAWNCHER` themes so any AI tool can author and validate themes or assist with Android edits. See [`ai-tools/README.md`](ai-tools/README.md).
