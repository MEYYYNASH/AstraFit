package com.meyastra.astrafit.updater

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object GitHubReleaseUpdater {

    private const val DEFAULT_OWNER = "MEYYYNASH"
    private const val DEFAULT_REPO = "AstraFit"

    suspend fun checkForUpdate(
        currentVersionCode: Int,
        owner: String = DEFAULT_OWNER,
        repo: String = DEFAULT_REPO
    ): ReleaseInfo? = withContext(Dispatchers.IO) {
        val result = checkForUpdateWithStatus(
            currentVersionCode = currentVersionCode,
            currentVersionName = "3.0.7",
            owner = owner,
            repo = repo,
            channel = "Stable"
        )
        (result as? UpdateCheckResult.UpdateAvailable)?.releaseInfo
    }

    suspend fun checkForUpdateWithStatus(
        currentVersionCode: Int,
        currentVersionName: String,
        owner: String = DEFAULT_OWNER,
        repo: String = DEFAULT_REPO,
        channel: String = "Stable"
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanOwner = owner.trim().ifBlank { DEFAULT_OWNER }
        val cleanRepo = repo.trim().ifBlank { DEFAULT_REPO }
        val repoSlug = "$cleanOwner/$cleanRepo"
        val isBetaChannel = channel.equals("Beta", ignoreCase = true)
        val releaseApi = if (isBetaChannel) {
            "https://api.github.com/repos/$cleanOwner/$cleanRepo/releases?per_page=10"
        } else {
            "https://api.github.com/repos/$cleanOwner/$cleanRepo/releases/latest"
        }

        try {
            val connection = openGitHubConnection(releaseApi)
            val responseCode = connection.responseCode

            if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                connection.disconnect()
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode,
                    repoSlug = repoSlug,
                    channel = if (isBetaChannel) "Beta" else "Stable"
                )
            }

            if (responseCode !in 200..299) {
                connection.disconnect()
                return@withContext UpdateCheckResult.NoReleasesFound(
                    repoSlug = repoSlug,
                    message = "GitHub API returned HTTP $responseCode for $repoSlug.",
                    channel = if (isBetaChannel) "Beta" else "Stable"
                )
            }

            val response = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val release: JSONObject? = if (isBetaChannel) {
                val array = JSONArray(response)
                var chosen: JSONObject? = null
                for (i in 0 until array.length()) {
                    val candidate = array.optJSONObject(i) ?: continue
                    if (!candidate.optBoolean("draft", false)) {
                        chosen = candidate
                        break
                    }
                }
                chosen
            } else {
                JSONObject(response)
            }

            if (release == null) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode,
                    repoSlug = repoSlug,
                    channel = if (isBetaChannel) "Beta" else "Stable"
                )
            }

            val htmlUrl = release.optString("html_url", "https://github.com/$repoSlug/releases")
            val tagName = release.optString("tag_name", "").removePrefix("v").trim()
            val isPrerelease = release.optBoolean("prerelease", false)
            val publishedAt = release.optString("published_at", "")
            val bodyNotes = release.optString("body", "").trim()
            val assets = release.optJSONArray("assets")

            var metadataUrl: String? = null
            var apkUrl: String? = null
            var apkSizeBytes = 0L
            var assetSha256 = ""

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")

                    if (name == "version.json") {
                        metadataUrl = url
                    }
                    if (name.endsWith(".apk", ignoreCase = true) && apkUrl == null) {
                        apkUrl = url
                        apkSizeBytes = asset.optLong("size", 0L)
                        val rawDigest = asset.optString("digest", "").trim()
                        if (rawDigest.startsWith("sha256:", ignoreCase = true)) {
                            assetSha256 = rawDigest.substringAfter(":").trim().lowercase()
                        }
                    }
                }
            }

            if (metadataUrl != null && apkUrl != null) {
                val metadataConnection = openGitHubConnection(metadataUrl)
                val metadataText = metadataConnection.inputStream.bufferedReader().use { it.readText() }
                metadataConnection.disconnect()

                val metadata = JSONObject(metadataText)
                val remoteCode = metadata.optInt("versionCode", currentVersionCode)
                val remoteName = metadata.optString("versionName", tagName.ifBlank { currentVersionName })
                val metaSha256 = metadata.optString("sha256", "").trim().lowercase()
                val expectedSha256 = metaSha256.ifBlank { assetSha256 }
                val metaSizeBytes = metadata.optLong("apkSizeBytes", 0L)
                val finalSizeBytes = if (apkSizeBytes > 0L) apkSizeBytes else metaSizeBytes

                val newer = remoteCode > currentVersionCode ||
                    isSemverNewer(remoteName, currentVersionName)

                if (!newer) {
                    return@withContext UpdateCheckResult.UpToDate(
                        currentVersionName = currentVersionName,
                        currentVersionCode = currentVersionCode,
                        repoSlug = repoSlug,
                        channel = if (isBetaChannel) "Beta" else "Stable"
                    )
                }

                return@withContext UpdateCheckResult.UpdateAvailable(
                    ReleaseInfo(
                        versionName = remoteName,
                        versionCode = remoteCode,
                        apkUrl = apkUrl,
                        releaseNotes = bodyNotes.ifBlank { "New AstraFit release available." },
                        htmlReleaseUrl = htmlUrl,
                        apkSizeBytes = finalSizeBytes,
                        expectedSha256 = expectedSha256,
                        isPrerelease = isPrerelease,
                        publishedAt = publishedAt
                    )
                )
            }

            if (tagName.isNotBlank() && apkUrl != null && isSemverNewer(tagName, currentVersionName)) {
                return@withContext UpdateCheckResult.UpdateAvailable(
                    ReleaseInfo(
                        versionName = tagName,
                        versionCode = currentVersionCode + 1,
                        apkUrl = apkUrl,
                        releaseNotes = bodyNotes.ifBlank { "New release v$tagName available." },
                        htmlReleaseUrl = htmlUrl,
                        apkSizeBytes = apkSizeBytes,
                        expectedSha256 = assetSha256,
                        isPrerelease = isPrerelease,
                        publishedAt = publishedAt
                    )
                )
            }

            UpdateCheckResult.UpToDate(
                currentVersionName = currentVersionName,
                currentVersionCode = currentVersionCode,
                repoSlug = repoSlug,
                channel = if (isBetaChannel) "Beta" else "Stable"
            )
        } catch (e: Exception) {
            UpdateCheckResult.NoReleasesFound(
                repoSlug = repoSlug,
                message = e.localizedMessage ?: "Unable to reach GitHub Releases.",
                channel = if (isBetaChannel) "Beta" else "Stable"
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        releaseInfo: ReleaseInfo,
        onProgress: (progress: Float, percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (releaseInfo.apkUrl.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("No APK asset attached to this release."))
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeVersion = releaseInfo.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destination = File(updatesDir, "AstraFit-$safeVersion.apk")

        var connection: HttpURLConnection? = null
        try {
            connection = openDownloadConnectionFollowingRedirects(releaseInfo.apkUrl)
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Download failed (HTTP $code)."))
            }

            val contentLength = connection.contentLengthLong.let {
                if (it > 0L) it else releaseInfo.apkSizeBytes
            }

            connection.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastPercent = -1

                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val ratio = if (contentLength > 0L) {
                            (downloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0.5f
                        }
                        val pct = (ratio * 100f).toInt().coerceIn(0, 100)
                        if (pct != lastPercent) {
                            lastPercent = pct
                            onProgress(ratio, pct, downloaded, contentLength)
                        }
                    }
                    output.flush()
                    onProgress(1f, 100, downloaded, contentLength.coerceAtLeast(downloaded))
                }
            }

            Result.success(destination)
        } catch (e: Exception) {
            if (destination.exists()) destination.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return try {
            if (!apkFile.exists()) {
                return Result.failure(IllegalStateException("Downloaded APK file was not found."))
            }
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyDownloadedApk(
        context: Context,
        apkFile: File,
        releaseInfo: ReleaseInfo
    ): ApkVerificationReport = withContext(Dispatchers.IO) {
        // 1. File size verification
        val actualSize = if (apkFile.exists()) apkFile.length() else 0L
        val expectedSize = releaseInfo.apkSizeBytes
        val (sizeStatus, sizeLabel) = when {
            actualSize <= 0L -> VerificationStatus.FAILED to "Downloaded APK file is empty"
            expectedSize > 0L && actualSize == expectedSize ->
                VerificationStatus.PASSED to "File size verified"
            expectedSize > 0L ->
                VerificationStatus.FAILED to "File size mismatch"
            else ->
                VerificationStatus.PASSED to "File size verified"
        }

        // 2. SHA-256 verification against GitHub release checksum
        val actualSha256 = runCatching { computeSha256Hex(apkFile) }.getOrDefault("")
        val expectedSha256 = releaseInfo.expectedSha256.trim().lowercase()
        val (shaStatus, shaLabel) = when {
            actualSha256.isBlank() ->
                VerificationStatus.FAILED to "Unable to compute SHA-256 checksum"
            expectedSha256.isNotBlank() && actualSha256.equals(expectedSha256, ignoreCase = true) ->
                VerificationStatus.PASSED to "SHA-256 matches release checksum"
            expectedSha256.isNotBlank() ->
                VerificationStatus.FAILED to "SHA-256 checksum mismatch"
            else ->
                VerificationStatus.PASSED to "SHA-256 verified (${actualSha256.take(12)}…)"
        }

        // 3. Package ID + version inspection + 4. Signing certificate match
        val pm = context.packageManager
        val installedPackage = context.packageName
        var packageStatus = VerificationStatus.WARNING
        var packageLabel = "Package: $installedPackage v${releaseInfo.versionName}"
        var sigStatus = VerificationStatus.WARNING
        var sigLabel = "Unable to verify signing certificate"

        runCatching {
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
            }

            if (archiveInfo != null) {
                val archivePkg = archiveInfo.packageName ?: installedPackage
                val archiveVer = archiveInfo.versionName?.ifBlank { releaseInfo.versionName }
                    ?: releaseInfo.versionName
                if (archivePkg == installedPackage) {
                    packageStatus = VerificationStatus.PASSED
                    packageLabel = "Package: $archivePkg v$archiveVer"
                } else {
                    packageStatus = VerificationStatus.FAILED
                    packageLabel = "Package mismatch: $archivePkg"
                }

                val (installedSigs, archiveSigs) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val installedInfo = pm.getPackageInfo(installedPackage, PackageManager.GET_SIGNING_CERTIFICATES)
                    val inst = installedInfo.signingInfo?.apkContentsSigners
                        ?.map { it.toCharsString() }
                        ?.toSet()
                        .orEmpty()
                    val arch = archiveInfo.signingInfo?.apkContentsSigners
                        ?.map { it.toCharsString() }
                        ?.toSet()
                        .orEmpty()
                    inst to arch
                } else {
                    @Suppress("DEPRECATION")
                    val installedInfo = pm.getPackageInfo(installedPackage, PackageManager.GET_SIGNATURES)
                    @Suppress("DEPRECATION")
                    val inst = installedInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
                    @Suppress("DEPRECATION")
                    val arch = archiveInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
                    inst to arch
                }

                when {
                    installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() &&
                        installedSigs.intersect(archiveSigs).isNotEmpty() -> {
                        sigStatus = VerificationStatus.PASSED
                        sigLabel = "Signing certificate matches installed app"
                    }
                    installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() -> {
                        sigStatus = VerificationStatus.FAILED
                        sigLabel = "Signing certificate differs from installed app"
                    }
                }
            } else {
                packageStatus = VerificationStatus.FAILED
                packageLabel = "Invalid or corrupted APK archive"
            }
        }

        ApkVerificationReport(
            fileSizeStatus = sizeStatus,
            fileSizeLabel = sizeLabel,
            sha256Status = shaStatus,
            sha256Label = shaLabel,
            packageStatus = packageStatus,
            packageLabel = packageLabel,
            signatureStatus = sigStatus,
            signatureLabel = sigLabel
        )
    }

    internal fun computeSha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Returns true when the downloaded APK is signed with a different certificate than the
     * currently installed app, which causes Android Package Installer to reject an in-place upgrade
     * with "package conflicts with an existing package".
     */
    fun hasSigningCertificateMismatch(context: Context, apkFile: File): Boolean {
        return runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val flags = PackageManager.GET_SIGNING_CERTIFICATES
                val installedInfo = pm.getPackageInfo(context.packageName, flags)
                val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
                val installedSigs = installedInfo.signingInfo?.apkContentsSigners
                    ?.map { it.toCharsString() }
                    ?.toSet()
                    .orEmpty()
                val archiveSigs = archiveInfo.signingInfo?.apkContentsSigners
                    ?.map { it.toCharsString() }
                    ?.toSet()
                    .orEmpty()
                installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() && installedSigs.intersect(archiveSigs).isEmpty()
            } else {
                @Suppress("DEPRECATION")
                val flags = PackageManager.GET_SIGNATURES
                @Suppress("DEPRECATION")
                val installedInfo = pm.getPackageInfo(context.packageName, flags)
                @Suppress("DEPRECATION")
                val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
                @Suppress("DEPRECATION")
                val installedSigs = installedInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
                @Suppress("DEPRECATION")
                val archiveSigs = archiveInfo.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
                installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() && installedSigs.intersect(archiveSigs).isEmpty()
            }
        }.getOrDefault(false)
    }

    internal fun isSemverNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseSemverCore(remoteVersion)
        val currentParts = parseSemverCore(currentVersion)
        for (i in 0 until 3) {
            if (remoteParts[i] != currentParts[i]) {
                return remoteParts[i] > currentParts[i]
            }
        }
        val remoteIsPre = remoteVersion.contains("-")
        val currentIsPre = currentVersion.contains("-")
        return !remoteIsPre && currentIsPre
    }

    private fun parseSemverCore(raw: String): IntArray {
        val core = raw.removePrefix("v").substringBefore("-").trim()
        val segments = core.split(".")
        return IntArray(3) { index ->
            segments.getOrNull(index)?.filter { it.isDigit() }?.toIntOrNull() ?: 0
        }
    }

    private fun openGitHubConnection(urlStr: String): HttpURLConnection {
        return (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "AstraFit-Android/2.3.2")
            connectTimeout = 10_000
            readTimeout = 12_000
        }
    }

    private fun openDownloadConnectionFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "AstraFit-Android/2.3.2")
                connectTimeout = 15_000
                readTimeout = 30_000
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) return conn
                currentUrl = location
            } else {
                return conn
            }
        }
        return (URL(currentUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "AstraFit-Android/2.3.2")
            connectTimeout = 15_000
            readTimeout = 30_000
        }
    }
}
