package dev.cluvex.strata.core.text

import dev.cluvex.strata.core.model.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Reads the target address of a Windows `.url` internet shortcut so the app can
 * hand the address to the system text share sheet instead of opening the file
 * in the text editor.
 */
object UrlShortcut {

    const val EXTENSION = "url"

    fun parse(text: String): String? {
        val url = text.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith("URL=", ignoreCase = true) }
            ?.substringAfter('=')
            ?.trim()
        return url?.takeIf { it.isNotEmpty() }
    }

    suspend fun resolve(item: FileItem, maxBytes: Int = 256 * 1024): String? = withContext(Dispatchers.IO) {
        runCatching {
            val file = item.access.file(item.path)
            val bytes = item.access.openInput(file).use { input ->
                val buffer = ByteArray(maxBytes)
                var total = 0
                while (total < maxBytes) {
                    val read = input.read(buffer, total, maxBytes - total)
                    if (read < 0) break
                    total += read
                }
                buffer.copyOf(total)
            }
            parse(String(bytes, Charsets.UTF_8))
        }.getOrNull()
    }
}
