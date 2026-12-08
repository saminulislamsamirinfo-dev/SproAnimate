# Spro Animate — Android App

Professional Android app for **Spro Animate** (Samir Pro Studio) — same
in-app-update pattern as Samir Pro Payments / SPFlix.

- **Package:** `com.samirprostudio.sproanimate` (never changes)
- **Version:** 1.0.0 (versionCode **1**) — see `version.json`
- **App:** single-activity WebView shell around the Spro Animate web app
  (Purple / White / Orange glossy theme, Anek Bangla, Bangla + English)
- **Icon:** glossy 3D "SA" logo (v13) in `files/spro-animate-logos/`

## What the app does

| Feature | How |
|---|---|
| Web app | WebView loads `WEB_APP_URL` (default `https://sproedit.samirprooofice.shop/`) |
| Splash | Native glossy SA splash while the web app loads |
| Login | Email + 6-digit OTP **inside the web app** (no password stored in the app) |
| Subscription | Plan tied to the Gmail, enforced by the web plan-gate; no plan → Buy Plan → pricing opens in the **phone browser** (Samir's purchase flow) |
| In-app update | On launch the app reads `version.json` (GitHub raw). Newer `versionCode` → glossy popup (version + what's new). APK downloads **in-app** via DownloadManager, then the installer prompt opens. Mandatory updates can't be dismissed and re-appear every launch until updated |
| Downloads | Render ZIP / thumbnail PNG / voice script download in-app via DownloadManager |
| Offline | Native offline screen with Retry instead of a blank page |
| Back | Goes back in the web app first |
| JS bridge | `window.SproAnimate.getAppVersion()`, `window.SproAnimate.checkForUpdate()` |

## Build

```bash
cd android
# First time: point at the local SDK (local.properties is git-ignored)
echo "sdk.dir=/home/hatch/workspace/android-toolchain/sdk" > local.properties
./gradlew assembleDebug          # debug APK
./gradlew assembleRelease        # release APK (signed with the shared studio keystore, if present)
```

Toolchain: Gradle 8.7 + AGP 8.5.2 + Kotlin 2.0.20 + JDK 21, all in
`~/workspace/android-toolchain/` (same as SproFlagsBattle / SamirProPayments).

Until the VPS wiring is done, build against the Muse artifact URL:

```bash
./gradlew assembleDebug -PwebAppUrl="https://<muse-artifact-url>/"
```

## Release process (every release — no exceptions)

1. Bump **versionCode +1** (strictly increasing) and **versionName** in
   `app/build.gradle.kts` **and** in `version.json` (keep them in sync).
2. Write the what's-new notes in `version.json` (`notes` Bangla,
   `notesEn` English). Set `mandatory: true` only for forced updates.
3. `./gradlew assembleRelease` → APK in `app/build/outputs/apk/release/`.
4. Upload the APK (host it — e.g. GitHub Release on the SproAnimate
   repo) and put its direct download URL in `version.json` → `apkUrl`.
5. Commit + push `version.json` (and the source) to the SproAnimate repo.
   The app picks the new version up on next launch — no store needed.
6. If Admin → Releases publishes the same version, keep `versionName`,
   `versionCode`, `apkUrl`, `notes`, `mandatory` identical in both places.

**Never** change the package name or the signing keystore — same package +
same certificate is what makes updates install in place (no uninstall ever).

## Signing

Release builds use Samir Pro Studio's shared keystore in
`SamirProPayments-Android/release/` (same keystore as Spro Pay / SPFlix).
The keystore + passwords are **never committed** (see `.gitignore`) and
never printed. If the keystore is absent, `assembleRelease` produces an
unsigned APK that must be signed on the build machine before publishing.

## Files

```
android/
├── version.json                 # update source of truth (versionCode/Name/apkUrl/notes/mandatory)
├── README.md                    # this file
├── PUSH-README.md               # GitHub push steps for Samir
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── app/
│   ├── build.gradle.kts         # package, versionCode/Name, signing
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/samirprostudio/sproanimate/
│       │   ├── MainActivity.kt      # WebView + splash + offline + update dialog
│       │   ├── AppConfig.kt         # web app URL / update URL / pricing URL
│       │   ├── UpdateChecker.kt     # version.json fetch + newer-than-installed
│       │   └── UpdateDownloader.kt  # in-app APK download + install prompt
│       └── res/                     # layouts, glossy drawables, SA launcher icons
```

## Open items

- `version.json` → `apkUrl` is empty until the first APK is hosted
  (first release: build → host → fill `apkUrl` → push).
- `WEB_APP_URL` defaults to `sproedit.samirprooofice.shop`; while the VPS
  wiring is pending, build with `-PwebAppUrl=<Muse artifact URL>`.
- Background "new version" phone notification (like Spro Pay's
  UpdateCheckWorker) is **not** in v1 — the launch popup is the
  primary alert; add WorkManager later if Samir wants it.
