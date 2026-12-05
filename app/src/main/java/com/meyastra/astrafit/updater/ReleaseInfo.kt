package com.meyastra.astrafit.updater

data class ReleaseInfo(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String,
    val releaseNotes: String,
    val htmlReleaseUrl: String = ""
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpdateAvailable(val releaseInfo: ReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int, val repoSlug: String) : UpdateCheckResult
    data class NoReleasesFound(val repoSlug: String, val message: String) : UpdateCheckResult
}
