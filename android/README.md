# Tasbih Online — Official Android App (`bd.orgs.tasbihonline.app`)

A production-ready, privacy-first, offline-capable Android app built with **Kotlin & Jetpack Compose** for [Tasbih Online](https://tasbih-online.orgs.bd/).

## Key Features
- **Offline-First Native Tasbih Counter**:
  - Instant startup and full offline counting with SQLite persistence & DataStore preferences.
  - Interactive animated 33-bead dial with multi-lap color progression.
  - Preset & custom targets (`33`, `99`, `100`, or custom `1..1,000,000`), `+1 / +5 / +10` tap steps, `-1` Decrease, 50-step `Undo`, and Save-to-History Reset confirmation.
  - Guided **After-Prayer Sequence (`33 · 33 · 33 + 1`)** following Sahih Muslim 597a.
  - Ergonomics: tactile haptics, subtle synthesized audio click (zero external audio files), optional keep-screen-awake (`FLAG_KEEP_SCREEN_ON`), and optional physical Volume-button counting.
- **Verified Dhikr Library (EN + বাংলা)**:
  - Built-in verified dhikrs with Arabic text visibly separated from transliteration, English/Bengali meaning, explanation, and Hadith/Qur'an references.
  - Create, edit, and delete personal custom dhikrs with strict input sanitization.
- **Offline-Aware Quran Reader**:
  - **Bundled Offline Surahs**: Searchable 114-Surah index plus 7 essential daily Surahs (*Al-Faatiha, Al-Asr, Al-Kawthar, Al-Kaafiroon, Al-Ikhlaas, Al-Falaq, An-Naas*) in Uthmani Arabic + English + বাংলা available 100% offline from first install.
  - **Hardened Full Reader**: Loads `https://tasbih-online.orgs.bd/quran` (or `/bn/quran`) in a strictly sandboxed HTTPS WebView with offline caching and seamless fallback.
- **On-Device History, Stats & Backup**:
  - Local SQLite session history & statistics (Total Count, Today, Completed Rounds, Active Days).
  - Storage Access Framework (SAF) JSON export/import compatible with `tasbih-online.orgs.bd` schema `v1` (no storage permission required).

## Security & Google Play Compliance
- `compileSdk = 36`, `targetSdk = 36` (Android 16 — compliant with Google Play's August 2026 policy), `minSdk = 24`.
- **Zero accounts, zero ads, zero analytics, zero cloud data collection.**
- Minimal normal permissions only: `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`.
- Strict HTTPS-only networking (`usesCleartextTraffic="false"`, system CAs only in `network_security_config.xml`).
- Hardened WebView (`UrlGuard` exact host allowlist, disabled `file://` & `content://` access, `MIXED_CONTENT_NEVER_ALLOW`, SSL error cancellation, Safe Browsing, zero exposed `@JavascriptInterface`).
- R8 code shrinking, obfuscation, and resource shrinking enabled on `release` builds.

## Building & Running

### Option A: Automated Cloud Build via GitHub Actions (Recommended)
1. Push this directory to a GitHub repository.
2. Open the **Actions** tab → **Android CI & Release Build**.
3. Download `tasbih-online-android-artifacts` containing:
   - Debug APK (`app-debug.apk`)
   - Release APK (`app-release*.apk`)
   - Google Play App Bundle (`app-release.aab`)
   - Unit test & Android Lint reports

See [docs/PLAY_STORE_GUIDE.md](docs/PLAY_STORE_GUIDE.md) for setting up release signing secrets and Google Play Console submission.

### Option B: Local Build (Android Studio / PC with JDK 17 + Android SDK 36)
```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
./gradlew assembleRelease bundleRelease
```

## Project Structure
- `domain/` — Pure Kotlin models, verified `DhikrCatalog`, and `CounterReducer`.
- `security/` — `UrlGuard`, `InputSanitizer`, and `BackupValidator` (2 MB cap + schema v1 sanitization).
- `data/` — SQLite `TasbihDatabaseHelper` (indexed, transactional), DataStore `PreferencesRepository`, `OfflineQuranRepository`, and `TasbihRepository`.
- `ui/` — Sanctuary Dark/Light/High-Contrast Compose theme, EN/বাংলা strings, and 5 adaptive screens (`Counter`, `Dhikr`, `Quran`, `History`, `Settings`).
