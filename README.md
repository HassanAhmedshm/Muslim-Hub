# Muslim Hub

**An offline-first, ad-free, bilingual (Arabic / English) Islamic companion for Android.**

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Latest Release](https://img.shields.io/github/v/release/HassanAhmedshm/Muslim-Hub?label=Download%20APK&color=24533F)](https://github.com/HassanAhmedshm/Muslim-Hub/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)](https://github.com/HassanAhmedshm/Muslim-Hub/releases/latest)
[![Kotlin & Jetpack Compose](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android CI](https://github.com/HassanAhmedshm/Muslim-Hub/actions/workflows/android.yml/badge.svg)](https://github.com/HassanAhmedshm/Muslim-Hub/actions/workflows/android.yml)

---

## Download

**Free forever — no ads, no analytics, no accounts.**

1. Download **`Muslim-Hub-v1.1.1.apk`** from the [**Latest GitHub Release**](https://github.com/HassanAhmedshm/Muslim-Hub/releases/latest).
2. Open the APK on your Android 8.0+ phone (enable *Install unknown apps* for your browser or file manager if prompted).
3. Verify the APK's **SHA-256 checksum** against the hash published in the release notes if you want to confirm file integrity.

### Auto-Updates with [Obtainium](https://obtainium.imranr.dev/)
Add this repository URL directly in Obtainium to receive future updates straight from GitHub Releases:
```text
https://github.com/HassanAhmedshm/Muslim-Hub
```

> Looking for a dedicated distraction-free Quran reader? Check out companion app [**نور · Noor — Minimalist Quran**](https://github.com/HassanAhmedshm/Noor).

---

## Why Muslim Hub?

- **100% Free & Open Source (MIT):** Built for the community — inspect, fork, translate, or build upon the code freely.
- **Offline-First:** Prayer times, Qiblah direction, 132 chapters of Hisn al-Muslim Azkar, Duas, bundled Hadiths, Tasbih, 3 bundled Adhan tracks, and home-screen widgets all work completely offline.
- **Zero Tracking or Ads:** No telemetry SDKs, no ad networks, no sign-ups.
- **Bilingual Arabic & English:** Full RTL/LTR support across screens, content, and widgets.

---

## Features

- **Astronomical Prayer Engine (`data/repository/PrayerTimeCalculator.kt`, `WorldCities.kt`, `alarm/LocationHelper.kt`)**
  - Powered by `com.batoulapps.adhan` with **12 calculation methods**: Egyptian, Umm al-Qura, Muslim World League, North America (ISNA), Karachi, Dubai, Qatar, Kuwait, Singapore, Moonsighting, Turkey, and Tehran.
  - Supports Shafi/Hanafi Asr juristic rules, high-latitude adjustments, per-prayer minute offsets, Hijri calendar conversion (`HijrahDate`), GPS location, and an offline world-city picker.
- **Boot-Resilient Exact Alarms & Dhikr Reminders (`alarm/`)**
  - `PrayerAlarmScheduler`, `PrayerAlarmReceiver`, and `BootAndTimeReceiver` schedule exact prayer alarms, pre-prayer reminders, midnight rollovers, and automatic rescheduling across device reboots, timezone changes, clock changes, and app updates.
  - `DhikrReminderScheduler` and `DhikrReminderWorker` deliver periodic WorkManager Dhikr notifications with configurable quiet hours (including overnight wrap-around windows).
- **Adhan Playback & On-Demand Audio Library (`service/`, `data/repository/AdhanCatalog.kt`)**
  - Foreground `AdhanPlaybackService` with `AudioFocusRequest` handling, alarm audio attributes, and hardware volume-button dismissal, plus `AdhanPreviewPlayer`.
  - Includes **3 bundled offline fallback tracks** (`adhan_makkah.m4a`, `adhan_fajr_makkah.m4a`, `adhan_gentle_chime.m4a`) and an on-demand catalog of **83 loudness-normalized (`loudnorm I=-16`) mono AAC tracks** (86 total in catalog) hosted in [`HassanAhmedshm/muslim-hub-adhans`](https://github.com/HassanAhmedshm/muslim-hub-adhans).
- **Sensor-Driven True-North Qiblah Compass (`ui/qiblah/CompassSensorManager.kt`, `QiblahScreen.kt`)**
  - Uses `TYPE_ROTATION_VECTOR` with `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD` fallback, true-north `GeomagneticField` magnetic declination compensation, display-rotation & vertical-hold axis remapping, and circular sin/cos low-pass smoothing.
- **Azkar, Duas, Hadith, Tajweed & Tasbih (`ui/`, `data/repository/`, `core/quran/TajweedRenderer.kt`)**
  - Bundled `azkar.json` (**132 categories** of Hisn al-Muslim with Uthmanic Quran excerpts), `duas.json` (**19 curated categories** from the Qur'an & Sunnah), and `hadiths.json` (**104 Hadiths across 7 categories** with bilingual explanations).
  - Live online browsing and search via [`HadeethEnc.com`](https://hadeethenc.com) (`HadeethEncApiClient`) with offline category caching, automatic offline fallback for opened hadiths, and bookmark caching.
  - **Bilingual Islamic Library (`ui/library/`, `IslamHouseApiClient`, `IslamHouseRepository`)** powered by [`IslamHouse.com`](https://islamhouse.com) — browse Arabic & English books, articles, and audio lectures with attachment links, offline list caching, and bookmarks.
  - 8-rule `TajweedRenderer` (light and dark palettes) for Quranic excerpts inside Azkar, plus `TasbihRepository` counters and presets.
- **Home-Screen Widgets (`widget/`)**
  - `PrayerTimesWidgetProvider` (adaptive regular & compact layouts), `RandomHadithWidgetProvider`, and `RandomDhikrWidgetProvider`, kept fresh through `WidgetUpdater`.

---

## Permissions & Privacy

Muslim Hub requests only the permissions required for its features — nothing is ever uploaded or shared:

| Permission | Why it is needed |
|---|---|
| `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` | Optional GPS lookup to calculate local prayer times and Qiblah direction (you can also pick a city manually offline). |
| `POST_NOTIFICATIONS` | Displaying prayer alerts, Adhan foreground playback controls, and Dhikr reminders. |
| `SCHEDULE_EXACT_ALARM` | Firing prayer time alarms at the exact minute. |
| `RECEIVE_BOOT_COMPLETED` | Automatically restoring scheduled prayer alarms after a phone restart. |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Playing full Adhan audio reliably while the screen is locked. |
| `VIBRATE` / `WAKE_LOCK` | Alarm vibration and ensuring the alarm plays when waking the device. |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Used **only** when you choose to download an optional Adhan track from GitHub, browse/cache online Hadiths from HadeethEnc.com, or browse the Islamic Library from IslamHouse.com. |

---

## Build & Development

**Prerequisites:** JDK 17, Android SDK 35 (`compileSdk = 35`, `minSdk = 26`).

```bash
# Run the 16 JVM unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build unsigned Release APK (or signed if keystore.properties / RELEASE_KEYSTORE_PROPERTIES is provided)
./gradlew assembleRelease
```

### Signed Release Builds (Maintainers)
Create a gitignored `keystore.properties` in the repo root (or point `RELEASE_KEYSTORE_PROPERTIES` to your properties file):
```properties
storeFile=/path/to/your-release.jks
storePassword=your-store-password
keyAlias=your-alias
keyPassword=your-key-password
```
Then run `./gradlew assembleRelease` to produce a signed APK at `app/build/outputs/apk/release/app-release.apk`.

### Asset Preparation Scripts
Bundled content preparation scripts live in [`scripts/prepare_assets.py`](scripts/prepare_assets.py) and [`scripts/build_duas.py`](scripts/build_duas.py).

---

## Contributing & Reporting Issues

Contributions, bug reports, translations, and feature ideas are warmly welcomed!

- Found a bug or prayer-time edge case? [**Open a Bug Report**](https://github.com/HassanAhmedshm/Muslim-Hub/issues/new?template=bug_report.yml).
- Have an idea? [**Request a Feature**](https://github.com/HassanAhmedshm/Muslim-Hub/issues/new?template=feature_request.yml) or join [**GitHub Discussions**](https://github.com/HassanAhmedshm/Muslim-Hub/discussions).
- Want to submit code? Read [`CONTRIBUTING.md`](CONTRIBUTING.md) first.

---

## License & Credits

- **Source code:** Licensed under the [**MIT License**](LICENSE). You are free to use, modify, fork, and distribute this project.
- **Fonts:**
  - `uthmanic_hafs.ttf` (KFGQPC HAFS Uthmanic Script 3.0) is bundled unmodified under the King Fahd Glorious Quran Printing Complex license ([`KFGQPC_FONT_LICENSE.txt`](KFGQPC_FONT_LICENSE.txt)).
  - `Amiri`, `Lateef`, `Scheherazade New`, and `Tajawal` fonts are bundled under the SIL Open Font License (OFL).
- **Libraries & APIs:**
  - Astronomical prayer & Qiblah math by [`batoulapps/adhan-java`](https://github.com/batoulapps/adhan-java).
  - Online Hadith encyclopedia powered by [`HadeethEnc.com`](https://hadeethenc.com).
  - Bilingual Islamic books, articles, and audio library powered by [`IslamHouse.com`](https://islamhouse.com).
  - On-demand compressed Adhan audio catalog hosted at [`HassanAhmedshm/muslim-hub-adhans`](https://github.com/HassanAhmedshm/muslim-hub-adhans).
