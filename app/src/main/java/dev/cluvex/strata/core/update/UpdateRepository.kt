package dev.cluvex.strata.core.update

import dev.cluvex.strata.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class NoReleaseException : IOException()

data class UpdateAsset(
    val name: String,
    val url: String,
    val apiUrl: String,
    val size: Long,
)

data class UpdateRelease(
    val tag: String,
    val title: String,
    val notes: String,
    val publishedAt: String,
    val pageUrl: String,
    val assets: List<UpdateAsset>,
)

@Serializable
private data class GitHubAsset(
    val name: String = "",
    val browser_download_url: String = "",
    val url: String = "",
    val size: Long = 0,
)

@Serializable
private data class GitHubRelease(
    val tag_name: String = "",
    val name: String = "",
    val body: String = "",
    val published_at: String = "",
    val html_url: String = "",
    val assets: List<GitHubAsset> = emptyList(),
)

object UpdateRepository {

    const val REPO = "disbishxb/Strata"

    val releasesUrl: String get() = "https://github.com/$REPO/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun latest(): Result<UpdateRelease> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$REPO/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Strata/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.code == 404) throw NoReleaseException()
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val text = response.body?.string().orEmpty()
                val payload = json.decodeFromString<GitHubRelease>(text)
                UpdateRelease(
                    tag = payload.tag_name,
                    title = payload.name.ifBlank { payload.tag_name },
                    notes = payload.body,
                    publishedAt = payload.published_at,
                    pageUrl = payload.html_url.ifBlank { releasesUrl },
                    assets = payload.assets
                        .filter { it.name.isNotBlank() && (it.url.isNotBlank() || it.browser_download_url.isNotBlank()) }
                        .map { UpdateAsset(it.name, it.browser_download_url, it.url, it.size) },
                )
            }
        }
    }

    suspend fun download(
        asset: UpdateAsset,
        directory: File,
        onProgress: (Float) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        directory.mkdirs()
        val safeName = File(asset.name).name.ifBlank { "strata-update.apk" }
        val target = File(directory, safeName)
        val part = File(directory, "$safeName.part")
        val downloadUrl = asset.apiUrl.ifBlank { asset.url }
        val request = Request.Builder()
            .url(downloadUrl)
            .header("User-Agent", "Strata/${BuildConfig.VERSION_NAME}")
            .header("Accept", if (asset.apiUrl.isBlank()) "*/*" else "application/octet-stream")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("Empty body")
            val total = body.contentLength().takeIf { it > 0 } ?: asset.size
            body.byteStream().use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var read = 0L
                    var lastPercent = -1
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        read += count
                        if (total > 0) {
                            val percent = (read * 100 / total).toInt()
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress(percent / 100f)
                            }
                        }
                    }
                }
            }
        }
        if (asset.size > 0 && part.length() != asset.size) {
            part.delete()
            throw IOException("Size mismatch")
        }
        if (target.exists()) target.delete()
        if (!part.renameTo(target)) {
            part.copyTo(target, overwrite = true)
            part.delete()
        }
        val header = target.inputStream().use { it.read() to it.read() }
        if (header.first != 'P'.code || header.second != 'K'.code) {
            target.delete()
            throw IOException("Not an APK")
        }
        target
    }

    fun isNewer(tag: String, current: String): Boolean {
        val latest = parseVersion(tag) ?: return tag.isNotBlank() && tag.trimStart('v', 'V') != current
        val installed = parseVersion(current) ?: return true
        for (index in 0 until maxOf(latest.size, installed.size)) {
            val a = latest.getOrElse(index) { 0 }
            val b = installed.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    fun pickAsset(release: UpdateRelease, abis: List<String>): UpdateAsset? {
        val apks = release.assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        if (apks.isEmpty()) return null
        for (abi in abis) {
            apks.firstOrNull { it.name.contains(abi, ignoreCase = true) }?.let { return it }
        }
        val abiTokens = listOf("arm64", "armeabi", "x86", "universal")
        return apks.firstOrNull { apk -> abiTokens.none { apk.name.contains(it, ignoreCase = true) } }
            ?: apks.first()
    }

    private fun parseVersion(raw: String): List<Int>? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')
        if (cleaned.isBlank()) return null
        val parts = cleaned.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: return null
        }
        return parts.ifEmpty { null }
    }
}
