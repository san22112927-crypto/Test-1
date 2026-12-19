# RapidsLauncher — Implementation Progress

**Current Status**: Blocks 1 through 8 implemented and verified via Gradle build (`assembleDebug`) and JVM/Robolectric test suite (`testDebugUnitTest`).

## Completed Blocks

- **Block 1 — Foundation**: Native Kotlin/Compose project configured (`com.aistudio.rapidslauncher.rpdxkp`), Home intent filter (`CATEGORY_HOME`, `CATEGORY_DEFAULT`), `InstalledAppsRepository` with pre-warmed synchronous icon `LruCache` + lazy shortcut loading, `SettingsRepository` (DataStore), `RapidsDatabase` (Room), direct-to-Home wallpaper-first `HomeScreen` with dismissible Default Home chip (no blocking wall), and translucent Niagara-style `AppListOverlay`.
- **Block 2 — App Navigation**: Zero-churn `LazyColumn` list, GPU-accelerated `AlphabetIndexBar` (`STRAIGHT_VERTICAL`, `CIRCULAR`, `OVAL`) with Niagara wave scrubbing on both index letters and app rows, right-edge swipe/scrub open & horizontal close, optional search disabled by default, long-press actions (lazy App Shortcuts, App Info, Uninstall, Rename, Custom Icon via Photo Picker or symbols, Hide App), and `HiddenAppsScreen`.
- **Block 3 — Floating Button & Gestures**: Single movable `FloatingShortcutButton` with 8 independent gesture slots, zero-delay single tap when double/triple taps are unbound, unified Home Arrange Mode (drag Clock, Music Player, Floating Button, and Widgets directly on the wallpaper), and `SecretGestureOverlay` with `$1` `UnistrokeRecognizer` + two-finger tap + salted SHA-256 PIN recovery.
- **Block 4 — Visual System**: Interactive `CustomizeDashboardScreen` with live `LiveMiniLauncherStage` preview, one-tap Vibe Switcher, `"Remix Vibe"` randomizer, 13 interactive studios, `ThemeStudioScreen` with modular mix-and-match + JSON import/export, `WallpaperStudioScreen` with cached wallpaper/depth cutout layers and Canvas ambient effects (`SNOW`, `RAIN`, `BUBBLES`, `FIREFLIES`), and 5 `HomeClockView` styles (including `NONE`).
- **Block 5 — Widgets & Music**: Non-destructive `RapidsAppWidgetHost` (`ACTION_APPWIDGET_BIND` + `APPWIDGET_CONFIGURE` + sizing + Room persistence), 5 built-in widgets, and `MusicPlayerCard` backed by `MediaSessionManager` and `AudioManager` output device detection (hidden cleanly when idle unless `"Always Show When Idle"` or Arrange Mode is enabled).
- **Block 6 — Notifications**: `RapidsNotificationListenerService` and `NotificationSummaryRepository` extracting conversation titles, unread/conversation counts, previews, `More` behavior, inline `RemoteInput` replies, and per-app privacy overrides.
- **Block 7 — Advanced Features**: Secret Gesture area/type/action customization, `BiometricAuthHelper` (`BiometricPrompt` + device credential fallback), `ZenModeManager` (timers, schedules, exceptions, Usage Access check), and honest platform-restriction disclosures.
- **Block 8 — Polish & Release**: All 13 Robolectric CUJ and unit tests passing (`testDebugUnitTest`), debug APK built (`app/build/outputs/apk/debug/app-debug.apk`), GitHub Actions workflow added (`.github/workflows/android.yml`), and full documentation authored.

## Outstanding / Physical Device Verification Needed

- Physical installation and frame-time profiling (`adb shell dumpsys gfxinfo`) on target Redmi Note 9S (Snapdragon 720G, Android 12) have not yet been performed because the cloud container has no ADB or attached physical hardware.
