# Tasbih Counter — The Door of Peace (শান্তির দরজা)

A lightweight, mobile-first, ad-free multilingual digital tasbih & dhikr counter showcase paired with [Tasbih Online](https://tasbih-online.orgs.bd/).

**Live Site:** https://tasbihcounter.seiamrbijoy400.workers.dev/  
**Main App:** https://tasbih-online.orgs.bd/

## International & Topic Cluster Routes
- **English (Default):** `/`
- **Bengali (`bn-BD`):** `/bn/` and `/bn/namazer-por-tasbih/`
- **Turkish (`tr` — Online Zikirmatik):** `/tr/`
- **Indonesian (`id` — Tasbih Digital):** `/id/`
- **Arabic (`ar` — مسبحة إلكترونية, RTL):** `/ar/`
- **French (`fr` — Compteur Tasbih):** `/fr/`
- **Urdu (`ur` — آن لائن تسبیح کاؤنٹر, RTL):** `/ur/`
- **Guides & Focused Counters:** `/subhanallah-counter/`, `/after-prayer-dhikr/`, `/quran-sajdah-guide/`
- **Free Mosque/Blog Embed Widget:** `/embed/` (`<iframe>` widget at `/embed/widget`)
- **Official Android App (`android/`):** Native Kotlin/Compose offline-first Tasbih, Dhikr library & hardened Quran reader built via GitHub Actions ([Download Latest APK](https://github.com/seiamrbijoy400-hub/TasbihCounter/releases/latest/download/TasbihOnline.apk))

## Key Highlights
- Pure static HTML, CSS, and vanilla JavaScript deployed on **Cloudflare Workers Static Assets** (zero WebGL, fast initial load under 210 KB).
- Interactive 33-bead radial dial counter and sequential `33 · 33 · 34` after-prayer tasbih counter with haptic feedback where supported.
- CSS 3D carved mosque door reveal (`rotateY ±75°`) with full `prefers-reduced-motion` static fallback.
- Privacy-first: zero ads, zero sign-up, and all user data stays on-device.
- Full technical SEO: `hreflang` cross-links, `sitemap.xml`, `IndexNow` verification, and `WebApplication` + `FAQPage` + `BreadcrumbList` JSON-LD.
