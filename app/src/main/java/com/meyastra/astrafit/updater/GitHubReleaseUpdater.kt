package com.meyastra.astrafit.updater

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GitHubReleaseUpdater {

    private const val DEFAULT_OWNER = "meyastra"
    private const val DEFAULT_REPO = "AstraFit"

    suspend fun checkForUpdate(
        currentVersionCode: Int,
        owner: String = DEFAULT_OWNER,
        repo: String = DEFAULT_REPO
    ): ReleaseInfo? = withContext(Dispatchers.IO) {
        val result = checkForUpdateWithStatus(
            currentVersionCode = currentVersionCode,
            currentVersionName = "1.0.0",
            owner = owner,
            repo = repo
        )
        (result as? UpdateCheckResult.UpdateAvailable)?.releaseInfo
    }

    suspend fun checkForUpdateWithStatus(
        currentVersionCode: Int,
        currentVersionName: String,
        owner: String = DEFAULT_OWNER,
        repo: String = DEFAULT_REPO
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanOwner = owner.trim().ifBlank { DEFAULT_OWNER }
        val cleanRepo = repo.trim().ifBlank { DEFAULT_REPO }
        val repoSlug = "$cleanOwner/$cleanRepo"
        val releaseApi = "https://api.github.com/repos/$cleanOwner/$cleanRepo/releases/latest"

        try {
            val connection = URL(releaseApi).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "AstraFit-Android")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                connection.disconnect()
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode,
                    repoSlug = repoSlug
                )
            }

            if (responseCode !in 200..299) {
                connection.disconnect()
                return@withContext UpdateCheckResult.NoReleasesFound(
                    repoSlug = repoSlug,
                    message = "GitHub API returned HTTP $responseCode for $repoSlug."
                )
            }

            val response = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val release = JSONObject(response)
            val htmlUrl = release.optString("html_url", "https://github.com/$repoSlug/releases")
            val tagName = release.optString("tag_name", "").removePrefix("v")
            val assets = release.optJSONArray("assets")

            var metadataUrl: String? = null
            var apkUrl: String? = null

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")

                    if (name == "version.json") {
                        metadataUrl = url
                    }
                    if (name.endsWith(".apk")) {
                        apkUrl = url
                    }
                }
            }

            if (metadataUrl != null && apkUrl != null) {
                val metadataConnection = URL(metadataUrl).openConnection() as HttpURLConnection
                metadataConnection.setRequestProperty("User-Agent", "AstraFit-Android")
                metadataConnection.connectTimeout = 10000
                metadataConnection.readTimeout = 10000

                val metadataText = metadataConnection.inputStream.bufferedReader().use { it.readText() }
                metadataConnection.disconnect()

                val metadata = JSONObject(metadataText)
                val remoteCode = metadata.optInt("versionCode", currentVersionCode)
                val remoteName = metadata.optString("versionName", tagName.ifBlank { currentVersionName })

                if (remoteCode <= currentVersionCode) {
                    return@withContext UpdateCheckResult.UpToDate(
                        currentVersionName = currentVersionName,
                        currentVersionCode = currentVersionCode,
                        repoSlug = repoSlug
                    )
                }

                return@withContext UpdateCheckResult.UpdateAvailable(
                    ReleaseInfo(
                        versionName = remoteName,
                        versionCode = remoteCode,
                        apkUrl = apkUrl,
                        releaseNotes = release.optString("body", "New AstraFit release available."),
                        htmlReleaseUrl = htmlUrl
                    )
                )
            }

            // If a release exists with an APK or tag even without version.json
            if (tagName.isNotBlank() && tagName != currentVersionName && apkUrl != null) {
                return@withContext UpdateCheckResult.UpdateAvailable(
                    ReleaseInfo(
                        versionName = tagName,
                        versionCode = currentVersionCode + 1,
                        apkUrl = apkUrl,
                        releaseNotes = release.optString("body", "New release v$tagName available."),
                        htmlReleaseUrl = htmlUrl
                    )
                )
            }

            UpdateCheckResult.UpToDate(
                currentVersionName = currentVersionName,
                currentVersionCode = currentVersionCode,
                repoSlug = repoSlug
            )
        } catch (e: Exception) {
            UpdateCheckResult.NoReleasesFound(
                repoSlug = repoSlug,
                message = e.localizedMessage ?: "Unable to reach GitHub Releases API."
            )
        }
    }
}
