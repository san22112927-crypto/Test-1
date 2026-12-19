# RapidsLauncher — Architecture & Platform Research

## 1. Reference Launcher Patterns Studied

- **Niagara-style vertical minimalism (e.g., Grace Launcher / Victoria Launcher patterns)**: Avoids dense icon grids and multi-page docks in favor of a single vertically scrolled alphabetical list paired with a thumb-reachable edge index strip.
- **Search & Modularity (e.g., Kvaesitso patterns)**: Separates widget hosting, media session observation, notification listening, and theme/layout configuration into reactive repositories so the home surface remains uncluttered and responsive.
- **System Integration (e.g., Lawnchair patterns)**: Standard `AppWidgetHost` lifecycle (`startListening` tied to application/host lifetime, explicit `allocateAppWidgetId` / `deleteAppWidgetId`, `ACTION_APPWIDGET_BIND` + `APPWIDGET_CONFIGURE` permission flow) and `LauncherApps` for multi-shortcut discovery.

All code in RapidsLauncher was written from scratch in Kotlin + Jetpack Compose with no third-party launcher code copied.

## 2. Key Android Platform Mechanisms & Constraints

1. **Default Home Role & Intent Filtering**:
   - `MainActivity` declares `ACTION_MAIN` with `CATEGORY_HOME`, `CATEGORY_DEFAULT`, and `CATEGORY_LAUNCHER`, `launchMode="singleTask"`, and `stateNotNeeded="true"`.
   - Default launcher prompting uses Android 10+ `RoleManager.ROLE_HOME` with fallback to `Settings.ACTION_HOME_SETTINGS`.
2. **Wallpaper-First Window & Depth Clock**:
   - `themes.xml` enables `android:windowShowWallpaper="true"` and transparent window background so system live wallpapers render natively behind the Compose surface when `WallpaperSource.SYSTEM_LIVE` is chosen.
   - For bundled and Photo-Picker static wallpapers, `WallpaperCanvas` computes a sky-contrast foreground cutout bitmap off the main thread (`Dispatchers.IO`) using `clock.depthSplitRatio`, allowing foreground peaks/silhouettes to overlap the clock digits cleanly without heavy ML model downloads.
3. **AppWidgetHost on Unprivileged Launchers**:
   - Non-system launchers cannot silently bind widgets; `RapidsAppWidgetHost` checks `bindAppWidgetIdIfAllowed` and launches `AppWidgetManager.ACTION_APPWIDGET_BIND` plus `ACTION_APPWIDGET_CONFIGURE` when required by the provider.
   - Third-party widget internal RemoteViews styling is controlled by each provider app.
4. **MediaSession & Notification Access**:
   - `MediaSessionManager.getActiveSessions(component)` and active notification inspection require explicit user opt-in via `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS` for `RapidsNotificationListenerService`.
   - Without Notification Access, media transport falls back cleanly to standard `AudioManager` media key dispatch without fabricating fake track metadata.
5. **App Lock & Zen Mode Boundaries on Android 12+**:
   - A standard Home launcher can gate launches initiated inside the launcher via `BiometricPrompt` or Zen countdown rules, and can inspect optional `PACKAGE_USAGE_STATS` if granted.
   - A standard launcher **cannot** prevent the user from opening apps via Recents, System Settings, Split Screen, or switching default launchers without Device Owner (`DevicePolicyManager`) or Accessibility/VPN workarounds. RapidsLauncher documents these limits transparently rather than faking system-wide lock enforcement.
