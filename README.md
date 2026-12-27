# Aniclock for Android

A home-screen clock widget for Android where pixel-art girls hold the digits. This is an Android port of [charlie0129/aniclock](https://github.com/charlie0129/aniclock), built with Kotlin and Jetpack Compose.

The widget shows hours and minutes, refreshes on every minute boundary, and keeps the girls on a transparent background by default. Frosted Glass is an optional, plain matte background with an adjustable blur strength.

**Download:** [Aniclock-1.3.0.apk](https://github.com/Kruz-mm/aniclock-android/releases/latest) · **Original project:** [charlie0129/aniclock](https://github.com/charlie0129/aniclock)

| Transparent (default) | Frosted Glass |
| --- | --- |
| ![Main screen with transparent background](docs/screenshots/app-main.png) | ![Main screen with Frosted Glass and the Blur slider](docs/screenshots/app-frosted.png) |

| Widget, transparent | Widget, Frosted Glass |
| --- | --- |
| ![Widget on a transparent background](docs/screenshots/widget-transparent.png) | ![Widget with a Frosted Glass background](docs/screenshots/widget-frosted.png) |

The widget captures above are rendered over a test wallpaper gradient to show how transparency and the frosted layer interact with what is behind the widget.

| Frosted Glass: Blur 0 | Blur 12 (default) | Blur 25 |
| --- | --- | --- |
| ![Frosted Glass at Blur 0](docs/screenshots/widget-frosted-clear.png) | ![Frosted Glass at Blur 12](docs/screenshots/widget-frosted.png) | ![Frosted Glass at Blur 25](docs/screenshots/widget-frosted-dense.png) |

More screenshots: [leading zero at 01:05](docs/screenshots/app-leading-zero.png), [leading zero on the widget](docs/screenshots/widget-leading-zero.png), [time zone picker](docs/screenshots/app-timezone.png), [Russian UI](docs/screenshots/app-russian.png), [small phone layout](docs/screenshots/app-small-phone.png), [light-theme widget](docs/screenshots/widget-frosted-day.png), [narrow widget](docs/screenshots/widget-narrow.png).

## Features

- **Home-screen widget, 4×2 by default.** Resize it freely; the digits rescale to fit the cell. A single row of four digits and a colon keeps the layout readable at any size.
- **Two backgrounds:**
  - **Transparent** (default): the girls sit directly on the wallpaper.
  - **Frosted Glass**: one plain, uniform translucent matte pane with a thin rim and rounded corners. No decorative blobs, highlights or gradients.
- **Adjustable blur, 0–25 (default 12).** A Blur slider appears when Frosted Glass is selected. In the app preview it controls a real Gaussian blur of the background behind the card. On the home-screen widget the same value controls the density of the frosted veil: 0 is a nearly clear haze (24% opaque), 25 is a dense milky layer (84% opaque).
- **Three digit art sets:** Mini (`s-static`), Midi (`m-static`) and Chibi (first frame of `s-animated`).
- **Time:** 24-hour format, or 12-hour format without AM/PM, matching the original widget. An optional **Leading zero in hours** switch pads single-digit hours, so 1:05 becomes 01:05.
- **Time zone:** follow the device (including daylight saving) or use a fixed UTC offset from UTC−12 to UTC+14.
- **No seconds, no milliseconds.** The widget refreshes once per minute via `AlarmManager`, with no foreground service, no permanent notification and no overlay permission.
- **Add from the app:** the "Add widget" button opens the system pin dialog. If the launcher does not support pinning, the app shows manual instructions instead.
- **Tap to configure:** tapping the widget opens the app.
- **English and Russian UI**, dark app theme, self-hosted Unbounded and Onest fonts.
- **No network access.** The app declares no `INTERNET` permission and collects no data.

## Requirements

| | |
| --- | --- |
| Minimum Android | Android 12 (API 31) |
| Target SDK | 36 (Android 16) |
| Package | `dev.kruz.aniclock` |
| Version | 1.3.0 (versionCode 4) |

## Install

1. Download `Aniclock-1.3.0.apk` from the [latest release](https://github.com/Kruz-mm/aniclock-android/releases/latest) or from the root of this repository.
2. Install it over ADB:

   ```bash
   adb install -r Aniclock-1.3.0.apk
   ```

   Or copy the APK to the phone and open it, allowing installation from unknown sources when prompted.

3. Open **Aniclock**, choose a digit style, background and time options. With Frosted Glass selected, set the Blur slider.
4. Tap **Add widget** and pick a spot on the home screen. Alternatively, long-press an empty area of the home screen, open **Widgets**, find **Aniclock** and drag it out.
5. Stretch the widget on the home screen if you want larger or smaller digits.

The APK is signed with a local release key (APK Signature Scheme v2). The keystore and `keystore.properties` stay local and are excluded from git; keep them if you plan to publish updates signed with the same identity.

## How Frosted Glass works

**In the app preview:** the card draws a blurred copy of the stage behind it. The blur radius in dp is exactly the Blur slider value, and a single uniform semi-transparent layer sits over the result. The preview is therefore a real frosted-glass blur.

**On the home screen:** Android widgets are drawn through `RemoteViews`, which cannot read or blur the live wallpaper behind them. (This is also why the app does not use a floating overlay or request "display over other apps".) The widget instead draws one uniform translucent rounded pane and sets its opacity from the Blur slider: `opacity = 0.24 + 0.60 × blur / 25`. Wallpaper colors show through the pane and are muted evenly, with no painted highlights or shapes. The widget files are `app/src/main/res/drawable/widget_bg_frosted.xml` and `app/src/main/res/drawable-night/widget_bg_frosted.xml`.

## Known limitations

- **No seconds or milliseconds.** The clock shows hours and minutes only and refreshes once per minute.
- **Frosted Glass on the home-screen widget is a uniform translucent veil, not an optical blur of the wallpaper.** The Blur slider changes how dense that veil is; true blur is used only in the app preview.
- **No animated GIFs in the widget.** `RemoteViews` cannot play animated GIFs, so the Chibi style uses the first frame of the `s-animated` art set as a static style.
- **12-hour time has no AM/PM marker**, matching the original aniclock behavior.
- **Fixed offsets are whole hours only.** Use the system time zone for regions with half-hour or 45-minute offsets and DST.
- **Exact alarms.** The minute refresh uses `USE_EXACT_ALARM` (Android 13+) and `SCHEDULE_EXACT_ALARM` (Android 12), the permitted use case for clock widgets. If exact alarms are unavailable, the app falls back to an inexact alarm.

## Build

Requirements: JDK 17 and the Android SDK with `platforms;android-36` and `build-tools;36.0.0`. Point Gradle at the SDK with `ANDROID_HOME` or a local `local.properties` containing `sdk.dir=/path/to/Android/Sdk`.

```bash
./gradlew assembleDebug          # debug APK
./gradlew testDebugUnitTest      # unit tests + rendered screenshots
./gradlew lintDebug              # Android Lint
./gradlew assembleRelease        # signed release APK
```

Toolchain versions are pinned in `gradle/libs.versions.toml`: Gradle 8.14.9, Android Gradle Plugin 8.13.2, Kotlin 2.5.0, Compose BOM 2026.06.01 (Compose UI 1.11.4, Material3 1.4.0). Newer Compose releases require compileSdk 37 and AGP 9.x, so they are intentionally not used.

For a signed release, create `keystore.properties` in the repository root:

```properties
storeFile=keystore/aniclock-release.jks
storePassword=change-me
keyAlias=aniclock
keyPassword=change-me
```

Without this file, `assembleRelease` produces an unsigned APK.

## Tests

```bash
./gradlew testDebugUnitTest
```

The suite currently contains 38 tests:

- `ClockLogicTest` covers digit formatting, leading-zero behavior (including the optional padded hour for 01:05, 00:05 and 12:05), 12/24-hour conversion, time zones, UTC labels, widget sizing math, the blur-to-veil-opacity mapping and next-minute scheduling.
- `WidgetRenderingTest` uses Robolectric to create the real `AppWidgetProvider`, apply `RemoteViews`, and verify the transparent background, the Frosted Glass veil size and opacity at different Blur values, light/night drawables, hidden and visible leading-zero hour digits, digit centering and alarm scheduling. It also renders the actual widget view to PNG over a test wallpaper.
- `MainActivityTest` launches the real activity and verifies defaults, style/background persistence, that the Blur slider appears only for Frosted Glass and saves its value, and that the Leading zero switch is persisted.
- `AniclockScreenshotTest` renders the Compose UI with Roborazzi in English and Russian, including the Frosted Glass preview at Blur 0, 12 and 25, a padded 01:05 preview, the time zone sheet, long-scroll layout and a small 360×740 dp phone.

Rendered test images are written to `app/build/outputs/roborazzi/`. The README screenshots in `docs/screenshots/` come from these renders. Robolectric runs the JVM tests at API 35 because emulating API 36 requires Java 21; the app itself compiles and targets API 36.

## Project structure

```text
app/src/main/java/dev/kruz/aniclock/
├── MainActivity.kt              # edge-to-edge activity, settings state, preview ticker, pin widget
├── data/
│   ├── ClockStyle.kt            # Mini, Midi, Chibi
│   ├── ClockBackground.kt       # Transparent, Frosted Glass
│   ├── FrostBlur.kt             # Blur range and veil opacity mapping
│   ├── ClockSettings.kt         # settings model
│   ├── SettingsRepository.kt    # SharedPreferences storage
│   └── ClockFace.kt             # digits, 12/24-hour logic, time zones, UTC labels
├── widget/
│   ├── AniclockWidgetProvider.kt
│   ├── WidgetUpdater.kt         # RemoteViews rendering, sizing, AlarmManager
│   ├── WidgetMetrics.kt         # pure sizing math
│   ├── WidgetAlarmReceiver.kt
│   └── SystemEventReceiver.kt   # reboot, time/time zone/locale changes, app update
└── ui/
    ├── AniclockScreen.kt        # settings screen, background picker, Blur slider
    ├── components/              # preview, pickers, time zone sheet, icons
    └── theme/                   # colors, typography, Material 3 theme

app/src/main/res/
├── drawable-nodpi/              # 4× widget art and 1× preview art
├── drawable/ + drawable-night/  # plain rounded pane for Frosted Glass
├── layout/widget_aniclock.xml
├── xml/aniclock_widget_info.xml
├── values/ + values-ru/         # strings
└── font/                        # Unbounded, Onest

app/src/test/                    # JUnit, Robolectric, Roborazzi
docs/screenshots/                # images used in this README
licenses/                        # font licenses and credits
```

## Credits

- **Pixel art:** 日下こかげ (Kusaka Kokage), [@K_KOKAGE](https://x.com/K_KOKAGE). Taken from the original aniclock assets (`public/s-static`, `public/m-static`, `public/s-animated`).
- **Original project:** [charlie0129/aniclock](https://github.com/charlie0129/aniclock) by charlie0129.
- **Fonts:** Unbounded by NaN and Onest by Simpals, both under the SIL Open Font License 1.1. License texts are in [`licenses/`](licenses/).
- **Android port:** written from scratch for this repository.

The original aniclock repository does not contain an explicit license file, so rights to the pixel art remain with its artist. For personal use this repository is ready to install; for commercial redistribution or a store release, clear the artwork rights with the original author first.
