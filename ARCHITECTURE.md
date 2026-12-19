# LAWNCHER — Technical Architecture

## Layer Overview (MVVM + Repository Pattern)

```text
MainActivity (FragmentActivity, Edge-to-Edge, Route Host)
  └── LauncherViewModel (StateFlow<LauncherUiState>, navigation, lock/zen, HTTP updates/theme fetch)
        ├── SettingsRepository (DataStore Preferences + ThemePresetDao + ThemeJsonCodec)
        ├── InstalledAppsRepository (LauncherApps, LruCache<Bitmap>, AppCustomizationDao, URL icon import)
        ├── RapidsAppWidgetHost (AppWidgetHost + PlacedWidgetDao — vertical left feed + swipable wallpaper slots)
        ├── NotificationSummaryRepository <--- RapidsNotificationListenerService
        ├── MediaControllerRepository (MediaSessionManager + AudioManager)
        ├── ZenModeManager / UsageBreakerManager (Focus schedules, daily limits, mindful launch pauses)
        └── BiometricAuthHelper (Jetpack BiometricPrompt + Device Credential fallback)
```

## Navigation & Gestures

- **Home Screen**: Full-bleed wallpaper (`WallpaperCanvas` defaulting to bundled F1 Paddock scene) with optional `HomeClockView`, swipable wallpaper widget slots (`WidgetLayer` via `HorizontalPager`), floating `+` direct-launch button (`FloatingShortcutButton`), and full 26-letter edge A–Z strip (`AlphabetIndexBar`). Long-pressing Home does **not** open customization; customization enters solely via **Settings & Customize** inside the `S` section of the app drawer.
- **Right Edge Inward Swipe / A–Z Tap (`AppListOverlay`)**: Single-column alphabetical vertical list with section headers (`A`, `B`, ..., `S`), per-app icon overrides, and **Safety & Wellbeing** + **Settings & Customize** placed natively under the **`S`** block.
- **Left Edge Inward Swipe (`LeftFoldersDrawer`)**: Strictly vertical scrollable `LazyColumn` feed (`left_widget_vertical_list`) featuring accessible **App Cluster** widgets alongside placed Android `AppWidget`s and custom tiles, an uncluttered top header (`Add`, `Edit`, `Close`), and horizontal swipe-left dismissal anywhere on the drawer straight back to the main wallpaper page.

## Persistence & Network

- **Jetpack DataStore (`rapids_launcher_settings`)**: Clock, app list, typography, alphabet navigation, floating `+` gesture bindings, wallpaper, music player, secret gesture zone, notifications, app lock, zen mode, and general settings.
- **Room Database (`rapids_launcher.db`)**: `app_customizations`, `placed_widgets`, `app_folders`, `theme_presets`, `secret_gestures`, `usage_rules`.
- **Network (`INTERNET` permission)**: Used cleanly on user action for HTTP/HTTPS custom app icon downloads, `.json` URL theme imports, opening the official Wix website or GitHub repository, and checking GitHub releases.
