package dev.cluvex.strata.core.media

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class LyricLine(val timeMs: Long, val text: String)

data class ParsedLyrics(
    val lines: List<LyricLine> = emptyList(),
    val synced: Boolean = false,
) {
    val isEmpty: Boolean get() = lines.isEmpty()
}

/**
 * LRC parsing and sidecar loading for the music player. Timed lines are kept
 * sorted, lines sharing a timestamp are merged (bilingual lyrics), and lines
 * without their own timestamp inherit the previous one like common players.
 */
object Lyrics {

    const val MAX_SIDECAR_BYTES = 512 * 1024

    private val timeTag = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]")
    private val enhancedTag = Regex("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?>")
    private val offsetTag = Regex("\\[offset:\\s*([+-]?\\d+)]", RegexOption.IGNORE_CASE)
    private val metaTag = Regex("^\\[[a-zA-Z#]+:.*]$")

    fun parse(raw: String): ParsedLyrics {
        val text = raw.replace("\r\n", "\n").replace('\r', '\n')
        val offset = offsetTag.find(text)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val timed = ArrayList<Pair<Long, String>>()
        val unsynced = ArrayList<String>()
        var lastTime: Long? = null
        var sawTime = false
        for (line in text.lineSequence()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            if (metaTag.matches(trimmed) && timeTag.find(trimmed) == null) continue
            val stamps = timeTag.findAll(trimmed).mapNotNull { m ->
                timestamp(m.groupValues[1], m.groupValues[2], m.groupValues[3])
            }.toList()
            val enhanced = enhancedTag.findAll(trimmed).mapNotNull { m ->
                timestamp(m.groupValues[1], m.groupValues[2], m.groupValues[3])
            }.toList()
            val times = (stamps + enhanced).distinct().sorted()
            var body = timeTag.replace(trimmed, "")
            body = enhancedTag.replace(body, "")
            body = body.trim()
            if (times.isEmpty()) {
                if (sawTime) {
                    // Untimed trailing lines belong to the previous timestamp.
                    val t = lastTime
                    if (t != null && body.isNotEmpty()) timed += t to body
                } else if (body.isNotEmpty()) {
                    unsynced += body
                }
            } else {
                sawTime = true
                for (t in times) {
                    lastTime = t
                    if (body.isNotEmpty()) timed += t to body
                }
            }
        }
        if (timed.isEmpty()) {
            if (unsynced.isEmpty()) return ParsedLyrics()
            val lines = unsynced.mapIndexed { i, s -> LyricLine(i.toLong(), s) }
            return ParsedLyrics(lines, synced = false)
        }
        val sorted = timed.map { (t, s) -> LyricLine((t + offset).coerceAtLeast(0L), s) }
            .sortedBy { it.timeMs }
        val merged = ArrayList<LyricLine>()
        for (line in sorted) {
            val tail = merged.lastOrNull()
            if (tail != null && tail.timeMs == line.timeMs && tail.text != line.text) {
                merged[merged.lastIndex] = tail.copy(text = tail.text + "\n" + line.text)
            } else {
                merged += line
            }
        }
        return ParsedLyrics(merged, synced = true)
    }

    private fun timestamp(min: String, sec: String, frac: String?): Long? {
        val m = min.toLongOrNull() ?: return null
        val s = sec.toLongOrNull() ?: return null
        if (s >= 60) return null
        val millis = when (frac?.length) {
            1 -> (frac.toLong() * 100)
            2 -> (frac.toLong() * 10)
            3 -> frac.toLong()
            else -> 0L
        }
        return m * 60_000L + s * 1000L + millis
    }

    private fun sidecarFile(song: File): File? {
        val base = song.nameWithoutExtension
        val dir = song.parentFile ?: return null
        val direct = File(dir, "$base.lrc")
        if (direct.isFile) return direct
        val lower = "$base.lrc".lowercase()
        return dir.listFiles()?.firstOrNull { it.isFile && it.name.lowercase() == lower }
    }

    suspend fun load(song: File, embedded: String? = null, readable: (File) -> File = { it }): ParsedLyrics =
        withContext(Dispatchers.IO) {
            val sidecar = sidecarFile(song)
            if (sidecar != null) {
                val parsed = runCatching {
                    val local = readable(sidecar)
                    if (local.length() > MAX_SIDECAR_BYTES) return@runCatching ParsedLyrics()
                    parse(local.readText(Charsets.UTF_8))
                }.getOrNull()
                if (parsed != null && !parsed.isEmpty) return@withContext parsed
            }
            if (!embedded.isNullOrBlank()) {
                val parsed = parse(embedded)
                if (!parsed.isEmpty) return@withContext parsed
                val plain = embedded.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (plain.isNotEmpty()) {
                    return@withContext ParsedLyrics(plain.mapIndexed { i, s -> LyricLine(i.toLong(), s) }, synced = false)
                }
            }
            ParsedLyrics()
        }
}
