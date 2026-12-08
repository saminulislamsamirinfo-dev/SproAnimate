package com.samirprostudio.sproanimate

import android.annotation.SuppressLint
import android.app.AlertDialog
import androidx.activity.ComponentActivity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.URLUtil
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Spro Animate — Android app (v1.0.0).
 *
 * A professional WebView shell around the Spro Animate web app, the same
 * shape as Samir Pro Payments / SPFlix:
 *  • Native glossy splash (SA logo) while the web app loads.
 *  • Email + OTP login and the subscription plan gate run INSIDE the
 *    web app — the app stores no passwords. No active plan → the web
 *    plan-gate shows Buy Plan; tapping it opens the pricing page in
 *    the phone browser (Samir's system: purchase happens in browser).
 *  • In-app update (launch check against version.json): a glossy
 *    purple/orange popup with version + what's new. The APK downloads
 *    IN-APP via DownloadManager (never a browser redirect) and the
 *    installer prompt follows. Mandatory updates cannot be dismissed
 *    and the popup returns on every launch until the app is updated.
 *  • File downloads from the web app (render ZIP / thumbnail PNG /
 *    voice script) download in-app via DownloadManager.
 *  • Back goes back in the web app first; offline/error shows a
 *    native retry screen instead of a blank page.
 *
 * JS bridge (for the web app): window.SproAnimate.getAppVersion()
 * and window.SproAnimate.checkForUpdate().
 */
class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var splash: View
    private lateinit var offlineView: View
    private lateinit var prefs: SharedPreferences

    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private var updateDialog: AlertDialog? = null
    private var updateDownloader: UpdateDownloader? = null
    private var pendingRelease: UpdateChecker.Release? = null
    private var pageLoaded = false

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = WebChromeClient.FileChooserParams.parseResult(
            result.resultCode, result.data
        )
        fileChooserCallback?.onReceiveValue(uris)
        fileChooserCallback = null
    }

    // ------------------------------------------------------------- lifecycle

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("spro_animate", Context.MODE_PRIVATE)

        webView = findViewById(R.id.webview)
        splash = findViewById(R.id.splash)
        offlineView = findViewById(R.id.offline_view)
        findViewById<Button>(R.id.retry_button).setOnClickListener { loadWebApp() }

        setupWebView()
        loadWebApp()
        checkForUpdate()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Mandatory update showing → back must not escape it.
                if (updateDialog?.isShowing == true &&
                    pendingRelease?.mandatory == true
                ) return
                if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
                else finish()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        // Re-check at most every 6 hours while the app is in use, so a
        // release published mid-day still reaches the user.
        val last = prefs.getLong("last_update_check", 0L)
        if (System.currentTimeMillis() - last > 6 * 60 * 60 * 1000L) checkForUpdate()
    }

    override fun onDestroy() {
        updateDownloader?.cancel()
        updateDialog?.dismiss()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- WebView

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.setBackgroundColor(Color.parseColor("#7C3AED"))
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            // The editor uploads images/voice files and plays audio/video.
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            setSupportMultipleWindows(false)
        }
        webView.addJavascriptInterface(AppBridge(), "SproAnimate")

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView, request: WebResourceRequest
            ): Boolean {
                val uri = request.url
                val host = uri.host.orEmpty()
                // Same web app → stay inside the app.
                if (host == AppConfig.APP_HOST || host.endsWith(".${AppConfig.APP_HOST}")) {
                    return false
                }
                // Everything else (pricing / buy-plan / external links) →
                // phone browser, per Samir's purchase flow.
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                pageLoaded = true
                offlineView.visibility = View.GONE
                splash.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView, request: WebResourceRequest, error: WebResourceError
            ) {
                if (!request.isForMainFrame) return
                pageLoaded = false
                splash.visibility = View.GONE
                offlineView.visibility = View.VISIBLE
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView,
                callback: ValueCallback<Array<Uri>>,
                params: FileChooserParams
            ): Boolean {
                fileChooserCallback?.onReceiveValue(null)
                fileChooserCallback = callback
                return try {
                    fileChooserLauncher.launch(params.createIntent())
                    true
                } catch (_: ActivityNotFoundException) {
                    fileChooserCallback = null
                    false
                }
            }
        }

        // In-app downloads (render ZIP, thumbnail PNG, voice script…):
        // DownloadManager, never a browser redirect.
        webView.setDownloadListener(DownloadListener { url, _, contentDisposition, mimeType, _ ->
            val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            try {
                val req = android.app.DownloadManager.Request(Uri.parse(url)).apply {
                    setTitle(fileName)
                    setNotificationVisibility(
                        android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                    )
                    setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS, fileName
                    )
                    setAllowedOverMetered(true)
                }
                val dm = getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                dm.enqueue(req)
                Toast.makeText(
                    this, "ডাউনলোড শুরু হয়েছে: $fileName", Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {
                Toast.makeText(this, "ডাউনলোড শুরু করা যায়নি", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadWebApp() {
        if (!isOnline()) {
            splash.visibility = View.GONE
            offlineView.visibility = View.VISIBLE
            return
        }
        offlineView.visibility = View.GONE
        splash.visibility = View.VISIBLE
        pageLoaded = false
        webView.loadUrl(AppConfig.webAppUrl)
        // Safety net: a hung load must not trap the user on the splash.
        splash.postDelayed({
            if (!pageLoaded) splash.visibility = View.GONE
        }, 12_000)
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // ---------------------------------------------------------- JS bridge

    inner class AppBridge {
        @JavascriptInterface
        fun getAppVersion(): String = BuildConfig.VERSION_NAME

        @JavascriptInterface
        fun checkForUpdate() {
            runOnUiThread { this@MainActivity.checkForUpdate() }
        }
    }

    // ------------------------------------------------------- in-app update

    private fun checkForUpdate() {
        if (updateDialog?.isShowing == true) return
        Thread {
            prefs.edit().putLong("last_update_check", System.currentTimeMillis()).apply()
            val release = UpdateChecker.fetchLatest() ?: return@Thread
            if (!UpdateChecker.isNewer(release)) return@Thread
            // Optional update dismissed this session for this version → nag
            // again only on the next cold launch.
            if (!release.mandatory &&
                prefs.getString("dismissed_update", "") == release.versionName
            ) return@Thread
            runOnUiThread { showUpdateDialog(release) }
        }.start()
    }

    @SuppressLint("InflateParams")
    private fun showUpdateDialog(release: UpdateChecker.Release) {
        pendingRelease = release
        val view = layoutInflater.inflate(R.layout.dialog_update, null)
        view.findViewById<ImageView>(R.id.update_logo)
            .setImageResource(R.mipmap.ic_launcher)
        view.findViewById<TextView>(R.id.update_version).text =
            "নতুন ভার্সন ${release.versionName} এসেছে!"
        view.findViewById<TextView>(R.id.update_current).text =
            "বর্তমান ভার্সন: ${BuildConfig.VERSION_NAME}"
        view.findViewById<TextView>(R.id.update_notes).text =
            release.notes.ifBlank { "নতুন ফিচার ও উন্নতি সহ।" }
        val progress = view.findViewById<ProgressBar>(R.id.update_progress)
        val status = view.findViewById<TextView>(R.id.update_status)
        val updateBtn = view.findViewById<Button>(R.id.update_button)
        val laterBtn = view.findViewById<Button>(R.id.later_button)
        if (release.mandatory) {
            laterBtn.visibility = View.GONE
            view.findViewById<TextView>(R.id.update_mandatory).visibility = View.VISIBLE
        }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(!release.mandatory)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        updateDialog = dialog

        updateBtn.setOnClickListener {
            updateBtn.isEnabled = false
            laterBtn.visibility = View.GONE
            progress.visibility = View.VISIBLE
            status.visibility = View.VISIBLE
            status.text = "ডাউনলোড শুরু হচ্ছে…"
            val fileName = "SproAnimate-${release.versionName}.apk"
            updateDownloader = UpdateDownloader(
                this,
                onProgress = { downloaded, total ->
                    runOnUiThread {
                        val pct = (downloaded * 100 / total).toInt()
                        progress.progress = pct
                        status.text = "ডাউনলোড হচ্ছে… $pct%"
                    }
                },
                onComplete = {
                    runOnUiThread {
                        status.text = "ডাউনলোড শেষ — ইনস্টল করুন"
                        progress.visibility = View.GONE
                        updateBtn.isEnabled = true
                        updateBtn.text = "ইনস্টল করুন"
                        updateBtn.setOnClickListener {
                            if (updateDownloader?.promptInstall() != true) {
                                Toast.makeText(
                                    this,
                                    "ইনস্টল খুলতে পারিনি — Downloads থেকে APK ট্যাপ করুন",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                },
                onFailed = {
                    runOnUiThread {
                        status.text = "ডাউনলোড ব্যর্থ হয়েছে — আবার চেষ্টা করুন"
                        progress.visibility = View.GONE
                        updateBtn.isEnabled = true
                    }
                },
            )
            updateDownloader?.start(release.apkUrl, fileName)
        }
        laterBtn.setOnClickListener {
            prefs.edit().putString("dismissed_update", release.versionName).apply()
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            updateDialog = null
            // Mandatory update: the popup returns on the next launch
            // (checkForUpdate runs at every cold start) until updated.
            if (release.mandatory) pendingRelease = null
        }
        dialog.show()
    }
}
