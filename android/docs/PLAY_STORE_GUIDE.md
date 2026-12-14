# Google Play Store Publishing & Signing Guide

## 1. Release Signing Setup (Upload Key)
Never commit `.jks` or `.keystore` files to Git. Generate an upload keystore on a secure machine:

```bash
keytool -genkeypair -v \
  -keystore tasbih-upload.jks \
  -alias tasbih-upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Encode it as base64 for GitHub Actions:
```bash
base64 -w 0 tasbih-upload.jks
```

Add these four secrets under **GitHub Repository → Settings → Secrets and variables → Actions**:
1. `ANDROID_KEYSTORE_BASE64`: base64 contents of `tasbih-upload.jks`
2. `ANDROID_KEYSTORE_PASSWORD`: keystore password
3. `ANDROID_KEY_ALIAS`: `tasbih-upload`
4. `ANDROID_KEY_PASSWORD`: key password

Re-run **Android CI & Release Build** to generate a signed `app-release.aab` ready for Google Play Console.

## 2. Google Play Console Checklist
- **Target API Level**: Configured to `targetSdk = 36` (Android 16), meeting Google Play's August 31, 2026 requirement.
- **App Access**: All features work without login or special access credentials.
- **Ads**: Select **"No, my app does not contain ads"**.
- **Data Safety Form**:
  - *"Does your app collect or share any of the required user data types?"* → **No**
  - All Tasbih counts, custom dhikrs, preferences, and session history remain strictly on-device in private app storage.
  - Note: The optional Full Quran Reader loads `https://tasbih-online.orgs.bd/quran` over HTTPS (no user identity, account, or personal data transmitted by the app).
- **Privacy Policy URL**:
  - Publish a dedicated `/privacy` page on `https://tasbih-online.orgs.bd/privacy` (Play Console requires a live Privacy Policy URL even for apps that collect zero data — you can mirror the disclosure in [SECURITY_AND_PRIVACY.md](SECURITY_AND_PRIVACY.md)).
- **Content Rating (IARC)**: Educational / Reference / Religious — All Ages (Everyone).
- **Minimum Functionality Check**: Native offline Tasbih dial, SQLite history/stats, custom dhikr CRUD, haptic/volume ergonomics, and bundled offline Surahs ensure the app provides complete native offline utility beyond a web wrapper.
