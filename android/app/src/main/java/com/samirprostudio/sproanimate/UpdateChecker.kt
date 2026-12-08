package com.samirprostudio.sproanimate

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * In-app update check — same shape as Samir Pro Payments / SPFlix:
 * a small JSON file is the source of truth:
 *   { "versionName": "1.1.0", "versionCode": 2,
 *     "apkUrl": "https://…/SproAnimate-1.1.0.apk",
 *     "mandatory": false,
 *     "notes": "…", "notesEn": "…" }
 *
 * A release counts as newer only when its versionCode is strictly
 * greater than the installed BuildConfig.VERSION_CODE. Network or parse
 * failure returns null — the app must never block on an update check.
 */
object UpdateChecker {

    data class Release(
        val versionName: String,
        val versionCode: Int,
        val apkUrl: String,
        val mandatory: Boolean,
        val notes: String,
    )

    /** Fetch + parse version.json. Runs on a background thread (caller). */
    fun fetchLatest(): Release? {
        return try {
            val url = URL(AppConfig.UPDATE_CHECK_URL)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "SproAnimate-Android")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            val release = Release(
                versionName = json.optString("versionName", ""),
                versionCode = json.optInt("versionCode", 0),
                apkUrl = json.optString("apkUrl", ""),
                mandatory = json.optBoolean("mandatory", false),
                notes = json.optString("notes", json.optString("notesEn", "")),
            )
            if (release.versionCode <= 0 || release.versionName.isBlank()
                || release.apkUrl.isBlank()
            ) return null
            release
        } catch (_: Exception) {
            null
        }
    }

    /** True only when the published build is newer than the installed one. */
    fun isNewer(release: Release): Boolean =
        release.versionCode > BuildConfig.VERSION_CODE
}
