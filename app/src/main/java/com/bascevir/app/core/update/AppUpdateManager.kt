package com.bascevir.app.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String) : UpdateCheckState
    data class Available(val release: ReleaseInfo) : UpdateCheckState
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateCheckState
    data class ReadyToInstall(val release: ReleaseInfo, val apkPath: String) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

object SemVerComparator {
    /**
     * candidate > current ise true doner (orn. "v0.3.0" > "0.2.0" -> true).
     */
    fun isNewerVersion(candidate: String, current: String): Boolean {
        val candParts = parseVersionNumbers(candidate)
        val currParts = parseVersionNumbers(current)
        if (candParts.isEmpty() || currParts.isEmpty()) return false

        val maxLen = maxOf(candParts.size, currParts.size)
        for (i in 0 until maxLen) {
            val c = candParts.getOrElse(i) { 0 }
            val cur = currParts.getOrElse(i) { 0 }
            if (c != cur) return c > cur
        }

        // Ayni sayisal surumde kararli surum, -dev/-alpha on-surumunden yenidir
        val currIsPreRelease = current.contains("-")
        val candIsPreRelease = candidate.contains("-")
        return currIsPreRelease && !candIsPreRelease
    }

    internal fun parseVersionNumbers(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        return cleaned.split(".")
            .mapNotNull { it.trim().toIntOrNull() }
    }
}

interface AppUpdateService {
    suspend fun fetchLatestRelease(): Result<ReleaseInfo>
    suspend fun downloadApk(
        release: ReleaseInfo,
        onProgress: (Float) -> Unit
    ): Result<String>

    fun canRequestPackageInstalls(): Boolean
    fun openUnknownSourcesSettings()
    fun launchApkInstaller(apkPath: String): Boolean
}

class GitHubAppUpdateManager(
    private val context: Context,
    private val repoOwner: String = "eekilinc",
    private val repoName: String = "BasCevir",
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) : AppUpdateService {

    override suspend fun fetchLatestRelease(): Result<ReleaseInfo> = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/$repoOwner/$repoName/releases/latest"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "BasCevir-Android")
            .get()
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(
                        "Güncelleme sunucusuna ulaşılamadı (HTTP ${response.code})."
                    )
                }
                parseReleaseJson(body)
            }
        }
    }

    override suspend fun downloadApk(
        release: ReleaseInfo,
        onProgress: (Float) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl
            ?: return@withContext Result.failure(
                IllegalStateException("Bu sürümde indirilebilir APK dosyası bulunamadı.")
            )

        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            // Eski onbellek APK dosyalarini temizle
            updatesDir.listFiles()?.forEach { old ->
                if (old.isFile) old.delete()
            }

            val safeVersion = release.versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetFile = File(updatesDir, "BasCevir-$safeVersion.apk")

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "BasCevir-Android")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("APK indirilemedi (HTTP ${response.code}).")
                }
                val body = response.body
                    ?: throw IllegalStateException("Boş indirme yanıtı alındı.")
                val totalBytes = body.contentLength().takeIf { it > 0L } ?: release.apkSizeBytes

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastReportedPercent = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val fraction = (downloaded.toFloat() / totalBytes.toFloat())
                                    .coerceIn(0f, 1f)
                                val pct = (fraction * 100).toInt()
                                if (pct != lastReportedPercent) {
                                    lastReportedPercent = pct
                                    onProgress(fraction)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }
            onProgress(1f)
            targetFile.absolutePath
        }
    }

    override fun canRequestPackageInstalls(): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    override fun openUnknownSourcesSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    override fun launchApkInstaller(apkPath: String): Boolean {
        val file = File(apkPath)
        if (!file.exists()) return false
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    internal fun parseReleaseJson(jsonBody: String): ReleaseInfo {
        val root = JSONObject(jsonBody)
        val tagName = root.optString("tag_name", "").trim()
        val versionName = tagName.removePrefix("v").removePrefix("V")
        val title = root.optString("name", tagName).ifBlank { tagName }
        val notes = root.optString("body", "").trim()
        val htmlUrl = root.optString(
            "html_url",
            "https://github.com/$repoOwner/$repoName/releases/latest"
        )

        val apkAssets = mutableListOf<Triple<String, String, Long>>()
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                val downloadUrl = asset.optString("browser_download_url", "")
                val size = asset.optLong("size", 0L)
                if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    apkAssets.add(Triple(name, downloadUrl, size))
                }
            }
        }

        // Cihazin ABI'sine uygun en kucuk APK'yi sec (bulunamazsa universal/ilk APK)
        val deviceAbis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        val chosen = apkAssets.firstOrNull { (name, _, _) ->
            deviceAbis.any { abi -> name.contains(abi, ignoreCase = true) }
        } ?: apkAssets.firstOrNull { (name, _, _) ->
            name.contains("universal", ignoreCase = true)
        } ?: apkAssets.firstOrNull()

        return ReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            title = title,
            releaseNotes = notes,
            htmlUrl = htmlUrl,
            apkDownloadUrl = chosen?.second,
            apkSizeBytes = chosen?.third ?: 0L
        )
    }
}
