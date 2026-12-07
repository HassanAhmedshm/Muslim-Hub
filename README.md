# Muslim Hub

An offline-first bilingual (Arabic / English) Islamic companion Android app built in Kotlin and Jetpack Compose (`minSdk = 26`, `targetSdk = 35`, `version 1.0.2`).

## Architecture & Core Modules

- **Astronomical Prayer Engine (`data/repository/PrayerTimeCalculator.kt`, `WorldCities.kt`, `alarm/LocationHelper.kt`)**: Powered by `com.batoulapps.adhan:adhan` with 12 calculation methods (Egyptian, Umm al-Qura, Muslim World League, North America, Karachi, Dubai, Qatar, Kuwait, Singapore, Moonsighting, Turkey, Tehran), Shafi/Hanafi Asr rules, high-latitude adjustments, per-prayer minute offsets, Hijri calendar conversion (`HijrahDate`), and Qibla bearing calculation.
- **Boot-Resilient Exact Alarms & Dhikr Reminders (`alarm/`)**:
  - `PrayerAlarmScheduler`, `PrayerAlarmReceiver`, and `BootAndTimeReceiver` schedule exact prayer alarms, pre-prayer reminders, midnight rollovers, and automatic rescheduling across reboot, timezone, and clock changes.
  - `DhikrReminderScheduler` and `DhikrReminderWorker` deliver periodic WorkManager Dhikr notifications respecting configurable quiet hours (including overnight wrap-around windows).
- **Adhan Playback & On-Demand CDN Library (`service/`, `data/repository/AdhanCatalog.kt`)**:
  - Foreground `AdhanPlaybackService` with `AudioFocusRequest` management, alarm audio attributes, and hardware volume-button dismissal, plus `AdhanPreviewPlayer`.
  - Ships 3 bundled offline fallback tracks (`adhan_makkah.m4a`, `adhan_fajr_makkah.m4a`, `adhan_gentle_chime.m4a`) and an on-demand 42-track loudness-normalized (`loudnorm I=-16`) mono AAC `24 kbps / 32 kHz` Adhan library managed via `AdhanDownloadManager` (`remote_adhans/` hosts the standalone `muslim-hub-adhans` catalog repository).
- **Sensor-Driven Qiblah Compass (`ui/qiblah/CompassSensorManager.kt`, `QiblahScreen.kt`)**: Uses `TYPE_ROTATION_VECTOR` with `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD` fallback, true-north `GeomagneticField` magnetic declination compensation, display-rotation and vertical-hold axis remapping, and circular sin/cos low-pass smoothing.
- **Azkar, Duas, Hadith, Tasbih & Tajweed (`ui/`, `data/repository/`, `core/quran/TajweedRenderer.kt`)**:
  - Bundled `azkar.json` (132 chapters of Hisn al-Muslim with embedded Uthmanic passages), `duas.json` (curated Qur'an & Sunnah occasions), and `hadiths.json` (7 categories with bilingual explanations), plus live online browsing/search via `HadeethEncApiClient` with offline bookmark caching.
  - 8-rule `TajweedRenderer` (light and dark palettes) for precomputed Tajweed spans and heuristic Quranic excerpts inside Azkar, plus `TasbihRepository` counters and presets.
- **Home-Screen Widgets (`widget/`)**: `PrayerTimesWidgetProvider` (adaptive regular/compact layouts), `RandomHadithWidgetProvider`, and `RandomDhikrWidgetProvider`, refreshed through `WidgetUpdater`.

## Build & Test

16 JVM unit tests across `PrayerTimeCalculatorTest`, `TajweedAndAccessibilityMathTest`, `AssetsIntegrityTest`, and `HadeethEncParsingTest`.

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build Debug / Release APK
./gradlew assembleDebug
./gradlew assembleRelease
```

Asset preparation scripts live in `scripts/prepare_assets.py` and `scripts/build_duas.py`.
