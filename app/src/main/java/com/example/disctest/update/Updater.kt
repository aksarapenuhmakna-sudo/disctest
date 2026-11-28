package com.example.disctest.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * ====== ATUR DI SINI ======
 * Ganti GITHUB_OWNER dengan username GitHub Anda dan GITHUB_REPO dengan nama repository
 * (repository harus PUBLIC agar APK bisa diunduh tanpa login).
 */
object UpdateConfig {
    const val GITHUB_OWNER = "aksarapenuhmakna-sudo"
    const val GITHUB_REPO = "disctest"

    val configured: Boolean get() = GITHUB_OWNER != "GANTI_USERNAME_GITHUB"
}

class ReleaseInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
)

/** Cek rilis terbaru di GitHub, unduh APK, lalu minta Android memasangnya. Semua fungsi jaringan harus dipanggil di thread IO. */
object Updater {

    fun currentVersion(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"

    /** Mengembalikan rilis terbaru (null jika rilis belum memiliki file .apk). */
    fun fetchLatest(): ReleaseInfo? {
        check(UpdateConfig.configured) { "Repository GitHub belum diatur (lihat UpdateConfig)." }
        val url = URL("https://api.github.com/repos/${UpdateConfig.GITHUB_OWNER}/${UpdateConfig.GITHUB_REPO}/releases/latest")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 20_000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "DiscTest-Android")
            if (conn.responseCode == 404) error("Belum ada rilis di GitHub.")
            if (conn.responseCode != 200) error("GitHub menjawab kode ${conn.responseCode}.")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val assets = json.optJSONArray("assets") ?: return null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                    return ReleaseInfo(
                        version = json.optString("tag_name"),
                        notes = json.optString("body"),
                        apkUrl = a.getString("browser_download_url"),
                        apkSize = a.optLong("size"),
                    )
                }
            }
            return null
        } finally {
            conn.disconnect()
        }
    }

    /** Mengunduh APK ke cache aplikasi. [onProgress] menerima 0f..1f. */
    fun download(context: Context, info: ReleaseInfo, onProgress: (Float) -> Unit): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, "DiscTest-${info.version}.apk")
        val conn = URL(info.apkUrl).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "DiscTest-Android")
            if (conn.responseCode != 200) error("Unduhan gagal (kode ${conn.responseCode}).")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: info.apkSize
            var done = 0L
            var lastPct = -1
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) {
                            val pct = (done * 100 / total).toInt()
                            if (pct != lastPct) { lastPct = pct; onProgress(done.toFloat() / total) }
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        return file
    }

    /**
     * Membuka pemasang paket Android. Jika izin "pasang aplikasi dari sumber ini" belum diberikan,
     * membuka halaman pengaturannya dan mengembalikan false (pengguna lalu menekan Pasang lagi).
     */
    fun install(context: Context, file: File): Boolean {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }
}
