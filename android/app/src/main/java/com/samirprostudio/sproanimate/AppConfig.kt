package com.samirprostudio.sproanimate

/**
 * Spro Animate — single place for the app's server-side addresses.
 *
 * WEB_APP_URL: the Spro Animate web app. Default is the VPS domain
 * https://sproedit.samirprooofice.shop/ (Samir's live domain for the
 * Remotion editor). Until the VPS wiring is done, build with the Muse
 * artifact URL instead — one flag, no code change:
 *   ./gradlew assembleDebug -PwebAppUrl="https://<artifact-url>/"
 *
 * UPDATE_CHECK_URL: version.json in the SproAnimate GitHub repo is the
 * source of truth for in-app updates (same file the Admin panel's
 * Releases tab publishes: versionName / versionCode / apkUrl / notes /
 * mandatory). The app reads it on every launch; a newer versionCode
 * triggers the update popup. If the repo/file is unreachable the app
 * just carries on silently — never blocks the user.
 *
 * Login / subscription: handled inside the web app (email + 6-digit OTP,
 * plan tied to the Gmail). The app never stores passwords. External
 * links (pricing / buy-plan) are opened in the phone browser — see
 * MainActivity.shouldOverrideUrlLoading.
 */
object AppConfig {
    /** Web app host — anything outside this host opens in the browser. */
    const val APP_HOST = "sproedit.samirprooofice.shop"

    /** Pricing / buy-plan page (opens in the browser, never in WebView). */
    const val PRICING_URL = "https://sproedit.samirprooofice.shop/"

    /** Update-check endpoint (version.json, GitHub raw). */
    const val UPDATE_CHECK_URL =
        "https://raw.githubusercontent.com/samirprostudio-dev/SproAnimate/main/version.json"

    /** Web app URL, baked in from BuildConfig (see app/build.gradle.kts). */
    val webAppUrl: String get() = BuildConfig.WEB_APP_URL
}
