# SproAnimate

**Spro Animate** — cloud animation & video creator by Samir Pro Studio
(Purple / White / Orange glossy UI, Anek Bangla font, Bangla + English).

Make Bangla + English cartoon videos: write a story, cast Bangladeshi-family
characters (18), add voices, render and publish to YouTube / Facebook.

## What is in this repo

| Path | What |
|---|---|
| `android/` | **Android app source** (v1.0.0, versionCode 1) — WebView shell + in-app update. See `android/README.md` for build & release steps. |
| `docs/` | Product plan + promo scripts. |
| `assets/logos/` | The "SA" app-icon logo versions (PNG, 1600×1600). v13 is the icon shipped in the Android app. |
| `web/` | **Web app source is NOT here** — see `web/README.md` for why. |

## Web app

The Spro Animate web app runs as a hosted app (Muse artifact
`spro-creatives-cloud-studio`, live, v40 as of Dec 8, 2026) at
`https://sproedit.samirprooofice.shop/` (VPS wiring still pending).
Login is email + 6-digit OTP; subscription plans are tied to the buyer's
Gmail (Monthly ৳250 / Yearly ৳1,990 / One-time Lifetime ৳200, 24h free
trial) and are managed from the Admin panel.

## Android app — quick start

```bash
cd android
echo "sdk.dir=$ANDROID_HOME" > local.properties   # local file, never committed
./gradlew assembleDebug
```

Releases: bump `versionCode` (+1, strictly increasing) in
`app/build.gradle.kts` **and** `android/version.json`, build
`assembleRelease`, upload the APK to a GitHub Release, put its URL in
`version.json` → `apkUrl`, push. The app checks that file on launch and
offers the update in-app (download + install inside the app, never via
browser). Package `com.samirprostudio.sproanimate` + signing keystore
never change — that is what makes updates install in place.

## Pricing / plans

Managed from the web Admin panel (Plans & Pricing). The Android app
enforces the same plan gate through the web app: no active plan → Buy
Plan → pricing opens in the phone browser.
