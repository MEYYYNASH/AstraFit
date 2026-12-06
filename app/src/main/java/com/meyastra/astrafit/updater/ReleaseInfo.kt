package com.meyastra.astrafit.updater

import java.io.File
import java.util.Locale

data class ReleaseInfo(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String,
    val releaseNotes: String,
    val htmlReleaseUrl: String = "",
    val apkSizeBytes: Long = 0L,
    val isPrerelease: Boolean = false,
    val publishedAt: String = ""
) {
    val formattedApkSize: String
        get() = when {
            apkSizeBytes >= 1_048_576L ->
                String.format(Locale.US, "%.1f MB", apkSizeBytes / 1_048_576.0)
            apkSizeBytes >= 1_024L ->
                String.format(Locale.US, "%d KB", apkSizeBytes / 1_024L)
            else -> "APK ready"
        }

    val formattedReleaseNotes: String
        get() = releaseNotes
            .replace("**", "")
            .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
            .trim()
}

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpdateAvailable(val releaseInfo: ReleaseInfo) : UpdateCheckResult
    data class UpToDate(
        val currentVersionName: String,
        val currentVersionCode: Int,
        val repoSlug: String,
        val channel: String = "Stable"
    ) : UpdateCheckResult

    data class NoReleasesFound(
        val repoSlug: String,
        val message: String,
        val channel: String = "Stable"
    ) : UpdateCheckResult
}

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(
        val progress: Float,
        val percent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState

    data class ReadyToInstall(
        val apkFile: File,
        val versionName: String,
        val hasSignatureMismatch: Boolean = false
    ) : UpdateDownloadState

    data class Error(val message: String) : UpdateDownloadState
}
