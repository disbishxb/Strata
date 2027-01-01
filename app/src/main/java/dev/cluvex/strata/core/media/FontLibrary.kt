package dev.cluvex.strata.core.media

import android.content.Context
import java.io.File

/**
 * Local font collection managed from the drawer's Fonts page and the font
 * viewer's import action. Files live under the app's private files directory
 * so they remain available after the original folder is unmounted.
 */
object FontLibrary {

    private val extensions = setOf("ttf", "otf", "ttc", "woff", "woff2")

    fun dir(context: Context): File = File(context.filesDir, "fonts").apply { mkdirs() }

    fun list(context: Context): List<File> {
        val dir = dir(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in extensions }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()
    }

    fun isSupported(name: String): Boolean = name.substringAfterLast('.', "").lowercase() in extensions

    fun import(context: Context, source: File): File {
        require(source.isFile && source.canRead()) { "Font file is not readable" }
        require(isSupported(source.name)) { "Not a font file" }
        FontInfoReader.read(source)
        val dir = dir(context)
        var name = source.name
        var target = File(dir, name)
        var index = 1
        while (target.exists()) {
            val base = source.nameWithoutExtension
            name = "$base ($index).${source.extension}"
            target = File(dir, name)
            index++
        }
        source.copyTo(target, overwrite = false)
        return target
    }

    fun remove(context: Context, file: File): Boolean {
        if (!file.isFile) return false
        val dir = dir(context).canonicalFile
        val target = file.canonicalFile
        if (!target.path.startsWith(dir.path + File.separator)) return false
        return target.delete()
    }
}
