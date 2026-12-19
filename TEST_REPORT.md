# RapidsLauncher — Test Report

## Summary

- **Test Environment**: Local JVM + Robolectric 4.16.1 (`@Config(sdk = [36])`) inside cloud build container
- **Physical Device Status**: Not yet installed or benchmarked on physical Redmi Note 9S (Snapdragon 720G, Android 12) — no ADB or physical hardware is attached to this environment.
- **Total Automated Tests Executed**: 13
- **Passed**: 13
- **Failed**: 0
- **Skipped**: 0
- **Verified APK Artifact**: `app/build/outputs/apk/debug/app-debug.apk` (23.9 MB, built via `./gradlew :app:assembleDebug`)

## Recorded Test Cases

| Test Name | Expected Result | Actual Result | Pass/Fail | Environment |
| --- | --- | --- | --- | --- |
| `ExampleRobolectricTest.appName_matchesRapidsLauncher` | `R.string.app_name` equals `"RapidsLauncher"` | Returned `"RapidsLauncher"` | Pass | Robolectric SDK 36 |
| `ExampleRobolectricTest.homeIntentFilter_resolvesMainActivity` | `ACTION_MAIN` + `CATEGORY_HOME` resolves `MainActivity` | Resolved `com.example.MainActivity` | Pass | Robolectric SDK 36 |
| `ExampleRobolectricTest.directHomeToAppListToCustomizeLiveStageToArrangeMode_cujWorks` | Direct Home launch -> dismiss Default Home chip -> 0ms Floating Button tap -> App List -> Customize Live Stage -> Arrange Mode -> Done -> Wallpaper Studio | All transitions, live stage, arrange mode, and studios rendered and clicked cleanly | Pass | Robolectric SDK 36 |
| `SettingsAndZenModeTest.modularThemeApplication_preservesUnrelatedSettings` | Applying Clock module from Alpine theme preserves `searchEnabled` | Clock updated, `searchEnabled` remained `true` | Pass | Robolectric SDK 36 |
| `SettingsAndZenModeTest.zenModeManager_respectsActiveTimerAndExceptions` | Active timer blocks restricted apps, allows exceptions, expires after duration | Restricted blocked, exception allowed, expired unblocked | Pass | Robolectric SDK 36 |
| `ThemeJsonCodecTest.builtInThemes_arePresentAndDistinct` | >= 4 built-in themes with unique IDs | 4 unique built-in themes verified | Pass | Robolectric SDK 36 |
| `ThemeJsonCodecTest.encodeAndDecode_roundTripsModularTheme` | JSON export and import preserve name, clock style, and font | Exact field equality after round-trip | Pass | Robolectric SDK 36 |
| `ThemeJsonCodecTest.decodeInvalidJson_returnsNullSafely` | Malformed JSON returns `null` without throwing | Returned `null` | Pass | Robolectric SDK 36 |
| `UnistrokeRecognizerTest.similarShapesMatchWithScaleAndTranslationInvariance` | Scaled/translated L-stroke matches template >= 0.85 | Score >= 0.85 | Pass | Robolectric SDK 36 |
| `UnistrokeRecognizerTest.distinctShapesDoNotMatch` | Circle stroke scores < 0.72 against L-template | Score < 0.72 | Pass | Robolectric SDK 36 |
| `UnistrokeRecognizerTest.pointSerializationRoundTripPreservesCount` | JSON point serialization preserves resampled points | Exact point count preserved | Pass | Robolectric SDK 36 |
| `UnistrokeRecognizerTest.pinHashingIsDeterministicAndUnique` | Salted SHA-256 PIN hashes match identically and differ across PINs | Verified | Pass | Robolectric SDK 36 |
| `ExampleUnitTest.addition_isCorrect` | Baseline JUnit check | Passed | Pass | JVM |

## Pending On-Device Verification (Redmi Note 9S, Android 12)

- Cold startup latency and 60 FPS frame-time profiling (`dumpsys gfxinfo`) under real installed packages, third-party `AppWidgetHost` widgets, live wallpapers, active `MediaSession`, and `BiometricPrompt`.
