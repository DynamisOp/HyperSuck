package com.megabyte11.hypersuck.core.update

import com.megabyte11.hypersuck.BuildConfig
import com.megabyte11.hypersuck.domain.model.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object UpdateChecker {

    private const val RELEASES_LIST_API = "https://api.github.com/repos/megabyte11/HyperSuck/releases?per_page=3"
    private const val FALLBACK_RELEASE_URL = "https://github.com/megabyte11/HyperSuck/releases/latest"

    /**
     * Lightweight 1-shot release check (5 s timeout, 0 % background work).
     * Reads published releases (both stable & pre-release, skipping drafts) and returns
     * AppUpdateInfo only if the newest tag is strictly greater than BuildConfig.VERSION_NAME.
     */
    suspend fun checkLatestRelease(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(RELEASES_LIST_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 5_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "HyperSuck/${BuildConfig.VERSION_NAME}")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val arr = JSONArray(body)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    if (obj.optBoolean("draft", false)) continue
                    val remoteTag = obj.optString("tag_name", "").trim()
                    if (remoteTag.isBlank()) continue
                    if (!isRemoteNewer(remoteTag, BuildConfig.VERSION_NAME)) return@runCatching null

                    val htmlUrl = obj.optString("html_url", FALLBACK_RELEASE_URL).ifBlank { FALLBACK_RELEASE_URL }
                    val rawNotes = obj.optString("body", "").trim()
                    val cleanNotes = cleanMarkdownForUi(rawNotes)
                    return@runCatching AppUpdateInfo(
                        latestTag = remoteTag,
                        releaseUrl = htmlUrl,
                        releaseNotes = cleanNotes
                    )
                }
                null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun cleanMarkdownForUi(raw: String): String {
        if (raw.isBlank()) return ""
        return raw.lines()
            .joinToString("\n") { line ->
                line.trimEnd()
                    .replace(Regex("^#{1,6}\\s*"), "")
                    .replace("**", "")
                    .replace("`", "")
                    .replace(Regex("^[-*]\\s+"), "• ")
            }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    internal fun isRemoteNewer(remoteTag: String, currentVersion: String): Boolean {
        val rParts = parseVersionParts(remoteTag)
        val cParts = parseVersionParts(currentVersion)
        if (rParts.isEmpty() || cParts.isEmpty()) return false
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val rv = rParts.getOrElse(i) { 0 }
            val cv = cParts.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val core = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return core.split(".").mapNotNull { it.trim().toIntOrNull() }
    }
}
