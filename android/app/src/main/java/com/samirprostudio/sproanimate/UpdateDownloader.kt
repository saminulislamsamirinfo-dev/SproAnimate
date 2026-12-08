package com.samirprostudio.sproanimate

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment

/**
 * In-app APK download — exactly the Samir Pro Payments / SPFlix flow:
 * the APK is downloaded INSIDE the app (DownloadManager, visible
 * notification + progress), never by redirecting to a browser/website.
 * When the download completes, the installer prompt opens from the
 * DownloadManager's own content URI — no FileProvider needed.
 *
 * The receiver stays registered only while a download is in flight.
 * If the user leaves the app mid-download, the system notification
 * still completes it; the next launch re-checks and, if the new APK
 * is already on disk, offers Install again.
 */
class UpdateDownloader(
    private val context: Context,
    private val onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    private val onComplete: () -> Unit,
    private val onFailed: () -> Unit,
) {
    private val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    var downloadId: Long = -1L
        private set

    private var receiver: BroadcastReceiver? = null
    @Volatile private var polling = false

    /** Start downloading [apkUrl]; returns the DownloadManager id. */
    fun start(apkUrl: String, fileName: String): Long {
        val request = DownloadManager.Request(Uri.parse(apkUrl)).apply {
            setTitle("Spro Animate আপডেট")
            setDescription("নতুন ভার্সন ডাউনলোড হচ্ছে…")
            setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS, fileName
            )
            setAllowedOverMetered(true)
            setAllowedOverRoaming(false)
        }
        downloadId = downloadManager.enqueue(request)
        registerReceiver()
        startPolling()
        return downloadId
    }

    private fun registerReceiver() {
        val r = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                if (id != downloadId) return
                stopPolling()
                when (queryStatus()) {
                    DownloadManager.STATUS_SUCCESSFUL -> onComplete()
                    else -> onFailed()
                }
            }
        }
        receiver = r
        context.registerReceiver(r, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
    }

    private fun startPolling() {
        polling = true
        Thread {
            while (polling) {
                val q = DownloadManager.Query().setFilterById(downloadId)
                downloadManager.query(q)?.use { c ->
                    if (c.moveToFirst()) {
                        val downloaded = c.getLong(
                            c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        )
                        val total = c.getLong(
                            c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                        )
                        val status = c.getInt(
                            c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                        )
                        if (total > 0) onProgress(downloaded, total)
                        if (status == DownloadManager.STATUS_SUCCESSFUL ||
                            status == DownloadManager.STATUS_FAILED
                        ) polling = false
                    }
                }
                if (polling) Thread.sleep(400)
            }
        }.start()
    }

    private fun stopPolling() {
        polling = false
        receiver?.let {
            try { context.unregisterReceiver(it) } catch (_: Exception) { /* already gone */ }
            receiver = null
        }
    }

    private fun queryStatus(): Int {
        val q = DownloadManager.Query().setFilterById(downloadId)
        downloadManager.query(q)?.use { c ->
            if (c.moveToFirst()) {
                return c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            }
        }
        return DownloadManager.STATUS_FAILED
    }

    /** Open the Android installer for the downloaded APK. */
    fun promptInstall(): Boolean {
        val uri = downloadManager.getUriForDownloadedFile(downloadId) ?: return false
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun cancel() {
        stopPolling()
        if (downloadId != -1L) {
            try { downloadManager.remove(downloadId) } catch (_: Exception) { /* ignore */ }
        }
    }
}
