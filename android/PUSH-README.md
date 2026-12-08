# Spro Animate Android — GitHub

Repo (created by Samir, Dec 8, 2026 via GitHub web UI):

```
https://github.com/saminulislamsamirinfo-dev/SproAnimate
```

Owner: **saminulislamsamirinfo-dev** · Public · first commit = this Android
app source (pushed Dec 8, 2026 via the GitHub git-db API).

## Clone / pull

```bash
git clone https://github.com/saminulislamsamirinfo-dev/SproAnimate.git
cd SproAnimate
```

## Push later changes

```bash
cd SproAnimate
git add .
git commit -m "Describe the change"
git push origin main
```

(If `git push` asks for credentials, use a personal access token with
`repo` scope — not a password.)

## First APK + version.json

1. `./gradlew assembleRelease` (signed with the shared studio keystore)
2. GitHub repo → **Releases** → **Draft a new release** → tag `v1.0.0` →
   upload `app/build/outputs/apk/release/app-release.apk`
3. Copy the APK's direct download URL and put it in `version.json` →
   `apkUrl`, then commit + push `version.json`.
4. From then on, every new release = bump versionCode, rebuild,
   upload APK to a new GitHub Release, update `version.json`, push.
   The app's launch check reads that file and offers the update in-app.

## Later — web app source

The Spro Animate **web app** source (artifact `spro-creatives-cloud-studio`)
is a separate push into the **same** `SproAnimate` repo when Samir says
so (e.g. under `web/`), keeping one repo per product.
