package com.reeler.app.core.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.reeler.app.R
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * In-app updater over GitHub Releases, ported from the KanbanCards desktop updater.
 *
 * Flow: read the latest published release, ignore drafts/prereleases, compare the tag with the
 * installed `versionName`, offer the release-note summary, download the APK with progress,
 * verify its SHA-256 when the release publishes checksums, verify that it is signed by the same
 * key as the installed app (the Android equivalent of the desktop Authenticode publisher check),
 * then hand it to the system package installer.
 */
class UpdateService(private val context: Context) {

    sealed interface DownloadOutcome {
        data class Success(val apk: File) : DownloadOutcome
        data class Failure(val message: String) : DownloadOutcome
        data object Cancelled : DownloadOutcome
    }

    private val packageManager: PackageManager get() = context.packageManager

    /** Installed version, e.g. `1.1.0`. */
    fun currentVersion(): String {
        return runCatching {
            packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }.getOrDefault("0.0.0")
    }

    /** False in the Play build: the store updates it, and it never checks or downloads anything. */
    fun canSelfInstall(): Boolean = context.resources.getBoolean(R.bool.self_update_install)

    fun isInstallPermissionGranted(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    fun openReleasePage(url: String? = null) {
        val target = url ?: RELEASES_URL
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(target)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /**
     * Blocking network call — invoke off the main thread.
     *
     * @param currentVersion installed `versionName`.
     */
    fun check(currentVersion: String): UpdateCheckResult {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Reeler/$currentVersion")
            }

            val code = connection.responseCode
            when {
                code == HttpURLConnection.HTTP_NOT_FOUND ->
                    UpdateCheckResult(null, "No public releases published on GitHub yet.")
                code !in 200..299 ->
                    UpdateCheckResult(null, "Update check failed (HTTP $code).")
                else -> parseRelease(connection.inputStream.bufferedReader().use { it.readText() }, currentVersion)
            }
        } catch (e: IOException) {
            UpdateCheckResult(null, "Could not connect to GitHub.")
        } catch (e: Exception) {
            UpdateCheckResult(null, "Could not read the release information.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseRelease(json: String, currentVersion: String): UpdateCheckResult {
        val root = JSONObject(json)
        if (root.optBoolean("draft", false)) {
            return UpdateCheckResult(null, "The latest release is still a draft.")
        }
        if (root.optBoolean("prerelease", false)) {
            return UpdateCheckResult(null, "The latest release is a prerelease.")
        }

        val tagName = root.optString("tag_name")
        if (UpdateVersion.parse(tagName) == null) {
            return UpdateCheckResult(null, "Could not determine the released version.")
        }

        if (!UpdateVersion.isNewer(tagName, currentVersion)) {
            return UpdateCheckResult(null, "Reeler is up to date (v$currentVersion).")
        }

        val version = UpdateVersion.normalize(tagName)
        val body = root.optString("body").takeIf { it.isNotBlank() }
        val title = root.optString("name").takeIf { it.isNotBlank() } ?: "Reeler v$version"
        val htmlUrl = root.optString("html_url").takeIf { it.isNotBlank() } ?: RELEASES_URL

        var apk: ReleaseAsset? = null
        var apkPriority = 0
        var checksum: ReleaseAsset? = null

        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.isBlank() || url.isBlank()) continue
                val item = ReleaseAsset(
                    name = name,
                    downloadUrl = url,
                    size = asset.optLong("size", 0L),
                    contentType = asset.optString("content_type").takeIf { it.isNotBlank() },
                )
                val priority = apkPriority(name)
                if (priority > apkPriority) {
                    apkPriority = priority
                    apk = item
                }
                if (checksum == null && isChecksumAsset(name)) checksum = item
            }
        }

        val update = UpdateInfo(
            version = version,
            tagName = tagName,
            title = title,
            htmlUrl = htmlUrl,
            rawBody = body,
            summary = ReleaseNotesParser.extractSummary(body),
            publishedAt = root.optString("published_at").takeIf { it.isNotBlank() },
            apkAsset = apk,
            checksumAsset = checksum,
        )
        return UpdateCheckResult(update, "Update available: v$version")
    }

    /**
     * Downloads [update]'s APK with progress (0–100), then verifies checksum and signing identity.
     * Blocking — invoke off the main thread.
     */
    fun downloadApk(update: UpdateInfo, onProgress: (Int) -> Unit): DownloadOutcome {
        val asset = update.apkAsset
            ?: return DownloadOutcome.Failure("This release has no APK attached.")
        if (!asset.downloadUrl.startsWith("https://", ignoreCase = true)) {
            return DownloadOutcome.Failure("Insecure download URL rejected.")
        }

        val directory = File(context.cacheDir, UPDATE_DIRECTORY).apply { mkdirs() }
        val safeName = asset.name.substringAfterLast('/').ifBlank { "Reeler-update.apk" }
        val target = File(directory, safeName)
        val part = File(directory, "$safeName.part")
        runCatching { part.delete() }

        return try {
            val expectedChecksum = update.checksumAsset?.let { readChecksum(it.downloadUrl, asset.name) }

            var connection: HttpURLConnection? = null
            try {
                connection = (URL(asset.downloadUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/octet-stream")
                    setRequestProperty("User-Agent", "Reeler/${update.version}")
                }
                if (connection.responseCode !in 200..299) {
                    return DownloadOutcome.Failure("Download failed (HTTP ${connection.responseCode}).")
                }

                val total = connection.contentLengthLong.takeIf { it > 0 } ?: asset.size
                var read = 0L
                var lastPercent = -1
                connection.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count <= 0) break
                            output.write(buffer, 0, count)
                            read += count
                            val percent = if (total > 0) ((read * 100) / total).toInt().coerceIn(0, 100) else 0
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress(percent)
                            }
                        }
                    }
                }

                val expectedTotal = if (asset.size > 0) asset.size else total
                if (expectedTotal > 0 && read < expectedTotal) {
                    part.delete()
                    return DownloadOutcome.Failure("Incomplete download ($read of $expectedTotal bytes).")
                }
            } finally {
                connection?.disconnect()
            }

            if (expectedChecksum != null) {
                val actual = sha256(part)
                if (!actual.equals(expectedChecksum, ignoreCase = true)) {
                    part.delete()
                    return DownloadOutcome.Failure("Checksum verification failed.")
                }
            }

            verifySigner(part)?.let { problem ->
                part.delete()
                return DownloadOutcome.Failure(problem)
            }

            runCatching { target.delete() }
            if (!part.renameTo(target)) {
                part.delete()
                return DownloadOutcome.Failure("Could not store the downloaded update.")
            }
            onProgress(100)
            DownloadOutcome.Success(target)
        } catch (e: IOException) {
            runCatching { part.delete() }
            DownloadOutcome.Failure("Download failed: ${e.message ?: "network error"}")
        }
    }

    /** Sends the verified APK to the system installer. */
    fun install(apk: File): Boolean {
        if (!isInstallPermissionGranted()) {
            openInstallPermissionSettings()
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.updates",
                apk,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse { false }
    }

    /**
     * The APK must be the same app, at the expected version, signed with the key that signed the
     * installed build — otherwise a tampered download could replace Reeler.
     */
    private fun verifySigner(apk: File): String? {
        val archive = runCatching {
            packageManager.getPackageArchiveInfo(
                apk.absolutePath,
                PackageManager.GET_SIGNING_CERTIFICATES,
            )
        }.getOrNull() ?: return "The downloaded file is not a valid app package."

        if (archive.packageName != context.packageName) {
            return "The downloaded app does not match Reeler."
        }

        val archiveSigners = archive.signingInfo?.apkContentsSigners
            ?: archive.signingInfo?.signingCertificateHistory
            ?: return "The downloaded app is not signed."
        val installedSigners = installedSigners() ?: return null

        val archiveSet = archiveSigners.map { sha256(it.toByteArray()) }.toSet()
        val installedSet = installedSigners.map { sha256(it.toByteArray()) }.toSet()
        if (archiveSet.isEmpty() || installedSet.isEmpty()) return null
        if (archiveSet.intersect(installedSet).isEmpty()) {
            return "The update is signed with a different key than this install."
        }
        return null
    }

    private fun installedSigners(): Array<Signature>? = runCatching {
        packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES,
        ).signingInfo?.apkContentsSigners
    }.getOrNull()

    private fun readChecksum(url: String, assetName: String): String? {
        if (!url.startsWith("https://", ignoreCase = true)) return null
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "Reeler")
            }
            if (connection.responseCode !in 200..299) return null
            parseChecksum(connection.inputStream.bufferedReader().use { it.readText() }, assetName)
        } catch (e: IOException) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        private const val GITHUB_OWNER = "danycli"
        private const val GITHUB_REPO = "Reeler"

        /** Override this to point the updater at a public manifest or mirror. */
        const val API_URL = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
        const val RELEASES_URL = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

        /** First background check after launch, matching the desktop app's 20 s delay. */
        const val FIRST_CHECK_DELAY_MS = 20_000L

        /** Repeat interval for background checks while the app is running. */
        const val CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L

        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 25_000
        private const val UPDATE_DIRECTORY = "updates"

        /** Installers rank by name so a release with several APKs prefers the release build. */
        fun apkPriority(name: String): Int {
            val lower = name.lowercase()
            if (!lower.endsWith(".apk")) return -1
            if (lower.contains("checksum") || lower.contains("sha256")) return -1
            return when {
                lower.contains("release") -> 3
                lower.contains("universal") -> 2
                else -> 1
            }
        }

        fun isChecksumAsset(name: String): Boolean {
            val lower = name.lowercase()
            return lower == "sha256sums" || lower == "sha256sums.txt" ||
                lower == "checksums.txt" || lower.endsWith(".sha256")
        }

        fun parseChecksum(text: String?, fileName: String): String? {
            if (text.isNullOrBlank()) return null
            val target = fileName.substringAfterLast('/')
            for (raw in text.split('\n', '\r')) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val parts = line.split(' ', '\t').filter { it.isNotEmpty() }
                if (parts.size >= 2) {
                    val hash = parts[0]
                    val candidate = parts[1].trimStart('*').substringAfterLast('/')
                    if (hash.length == 64 && candidate.equals(target, ignoreCase = true)) {
                        return hash.lowercase()
                    }
                } else if (parts.size == 1 && parts[0].length == 64) {
                    return parts[0].lowercase()
                }
            }
            return null
        }

        fun sha256(file: File): String = file.inputStream().use { sha256(it.readBytes()) }

        fun sha256(bytes: ByteArray): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
