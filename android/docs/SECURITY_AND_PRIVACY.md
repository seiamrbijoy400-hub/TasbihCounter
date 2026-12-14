# Security & Privacy Architecture

## Privacy Guarantees
- **No Account / No Tracking**: Zero analytics SDKs, zero crash-reporting telemetry, zero advertising IDs (`AD_ID` not declared).
- **On-Device Storage Only**:
  - Active counter, custom dhikrs, and session history live in private SQLite (`tasbih_online.db`).
  - Settings live in private Jetpack DataStore (`tasbih_prefs`).
  - `android:allowBackup="false"` and `data_extraction_rules.xml` prevent unintended unencrypted cloud/ADB extraction.
  - Users retain explicit ownership via SAF JSON Export/Import.

## Network & WebView Hardening
1. **Cleartext Traffic Blocked**: `android:usesCleartextTraffic="false"` and `network_security_config.xml` block all `http://` connections and trust system CAs only.
2. **Strict Host Allowlist (`UrlGuard`)**:
   - Only `https://tasbih-online.orgs.bd` (exact host, no credentials/userinfo, HTTPS only) is permitted inside the Quran WebView.
   - Subresources are filtered to `tasbih-online.orgs.bd` and Google Fonts (`fonts.googleapis.com`, `fonts.gstatic.com`).
   - Any external HTTPS reference link (e.g., `sunnah.com`) prompts the user before opening in the system browser.
   - `javascript:`, `file://`, `content://`, `data:`, and non-HTTPS top-level navigation schemes are blocked.
3. **Hardened WebView Surface**:
   - `allowFileAccess = false`, `allowContentAccess = false`, `saveFormData = false`, `setGeolocationEnabled(false)`.
   - `MIXED_CONTENT_NEVER_ALLOW` and Safe Browsing enabled.
   - Legacy JS interfaces (`searchBoxJavaBridge_`, `accessibility`, `accessibilityTraversal`) removed; zero `@JavascriptInterface` bridges exposed.
   - SSL certificate errors always call `handler.cancel()` and never bypass TLS errors.

## Input & Backup Safety
- `BackupValidator` enforces a **2 MB max payload cap**, validates `app == "tasbih-online"` and `version == 1`, bounds-checks numeric fields, caps list sizes, and strips HTML tags/control characters via `InputSanitizer` before persisting to parameterized SQLite statements.
