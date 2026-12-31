package com.saavan.music.data

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.saavan.music.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

data class AvailableUpdate(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String,
)

/** Checks the server for a new app version and installs the APK when the user taps the update icon. */
object UpdateManager {
    private val _update = MutableStateFlow<AvailableUpdate?>(null)
    val update: StateFlow<AvailableUpdate?> = _update

    suspend fun check(): AvailableUpdate? {
        return runCatching {
            val res = ApiClient.api.appVersion()
            if (res.versionCode > BuildConfig.VERSION_CODE && res.apkUrl.isNotBlank()) {
                val full = ApiClient.absoluteUrl(res.apkUrl) ?: res.apkUrl
                val u = AvailableUpdate(res.versionCode, res.versionName, full, res.notes)
                _update.value = u
                u
            } else {
                _update.value = null
                null
            }
        }.getOrNull()
    }

    fun downloadAndInstall(context: Context, update: AvailableUpdate) {
        val ctx = context.applicationContext
        try {
            if (!ctx.packageManager.canRequestPackageInstalls()) {
                val allow = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${ctx.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(allow)
                Toast.makeText(ctx, "Allow installs from Saavan, then tap the update icon again.", Toast.LENGTH_LONG).show()
                return
            }
            val dest = File(ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "saavan-update.apk")
            if (dest.exists()) dest.delete()
            val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val req = DownloadManager.Request(Uri.parse(update.apkUrl))
                .setTitle("Saavan ${update.versionName}")
                .setDescription("Downloading update…")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationUri(Uri.fromFile(dest))
            val downloadId = dm.enqueue(req)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                    if (id != downloadId) return
                    runCatching { ctx.unregisterReceiver(this) }
                    if (dest.exists()) installApk(ctx, dest)
                    else Toast.makeText(ctx, "Update download failed. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
            ContextCompat.registerReceiver(
                ctx, receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED
            )
            Toast.makeText(ctx, "Downloading Saavan ${update.versionName}…", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(ctx, "Update failed: ${e.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun installApk(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
