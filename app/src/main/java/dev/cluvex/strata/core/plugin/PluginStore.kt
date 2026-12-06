package dev.cluvex.strata.core.plugin

import android.content.Context
import dev.cluvex.strata.core.text.StgxRegistry
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

enum class PluginError {
    INVALID_ARCHIVE,
    MISSING_MANIFEST,
    INVALID_MANIFEST,
    EXISTS,
    UNSAFE_PATH,
    TOO_LARGE,
    IO,
    CREDENTIAL_IN_USE,
}

class PluginException(val error: PluginError, cause: Throwable? = null) : IOException(error.name, cause)

data class InstalledPlugin(
    val manifest: PluginManifest,
    val dir: File,
    val enabled: Boolean,
    val texts: Map<String, String>,
    val ui: PluginUi?,
    val actions: PluginActions,
    val grammars: List<File>,
    val installedAt: Long,
) {
    val id: String get() = manifest.id
    val credential: String get() = manifest.credential
    val isOfficial: Boolean get() = manifest.isOfficial

    val capabilities: List<String>
        get() = buildList {
            if (texts.isNotEmpty()) add("text")
            if (ui != null) add("ui")
            if (actions.open.isNotEmpty()) add("backend")
            if (grammars.isNotEmpty()) add("grammar")
        }
}

sealed interface PluginPreview {
    data class Invalid(val error: PluginError) : PluginPreview

    data class Ready(
        val manifest: PluginManifest,
        val installed: InstalledPlugin?,
        val credentialOwner: InstalledPlugin?,
    ) : PluginPreview
}

object PluginStore {
    private const val MAX_ARCHIVE_BYTES = 64L * 1024 * 1024
    private const val MAX_MANIFEST_BYTES = 256 * 1024
    private const val MAX_ENTRIES = 2000
    private const val PLUGIN_DIR = "plugins"
    private const val GRAMMAR_DIR = "stgx_extensions"
    private const val DISABLED = ".disabled"
    private const val INSTALLED = ".installed"

    fun pluginsDir(context: Context): File = File(context.filesDir, PLUGIN_DIR)

    fun list(context: Context): List<InstalledPlugin> {
        val dirs = pluginsDir(context).listFiles()
            ?.filter { it.isDirectory && !it.name.startsWith(".") }
            .orEmpty()
        return dirs.mapNotNull { read(it) }
            .sortedBy { it.manifest.name.lowercase() }
    }

    fun preview(context: Context, source: File): PluginPreview {
        if (!source.isFile) return PluginPreview.Invalid(PluginError.INVALID_ARCHIVE)
        if (source.length() > MAX_ARCHIVE_BYTES) return PluginPreview.Invalid(PluginError.TOO_LARGE)
        val manifest = try {
            readManifest(source)
        } catch (e: PluginException) {
            return PluginPreview.Invalid(e.error)
        } catch (e: Throwable) {
            return PluginPreview.Invalid(PluginError.INVALID_ARCHIVE)
        }
        val installed = File(pluginsDir(context), manifest.id).takeIf { it.isDirectory }?.let { read(it) }
        val owner = list(context).firstOrNull {
            it.manifest.credential == manifest.credential && it.manifest.id != manifest.id
        }
        return PluginPreview.Ready(manifest, installed, owner)
    }

    fun install(context: Context, source: File, replace: Boolean): InstalledPlugin {
        if (!source.isFile) throw PluginException(PluginError.INVALID_ARCHIVE)
        if (source.length() > MAX_ARCHIVE_BYTES) throw PluginException(PluginError.TOO_LARGE)
        val plugins = pluginsDir(context).apply { mkdirs() }
        val staging = File(plugins, ".staging-${UUID.randomUUID()}")
        try {
            extract(source, staging)
            val root = locateRoot(staging) ?: throw PluginException(PluginError.MISSING_MANIFEST)
            val manifestText = File(root, "manifest.json").readText()
            val manifest = runCatching { PluginJson.manifest(manifestText) }
                .getOrElse { throw PluginException(PluginError.INVALID_MANIFEST, it) }
            val clash = list(context).firstOrNull {
                it.manifest.credential == manifest.credential && it.manifest.id != manifest.id
            }
            if (clash != null) throw PluginException(PluginError.CREDENTIAL_IN_USE)
            val dest = File(plugins, manifest.id)
            if (dest.exists() && !replace) throw PluginException(PluginError.EXISTS)
            val backup = if (dest.exists()) File(plugins, ".old-${manifest.id}-${UUID.randomUUID()}") else null
            if (backup != null) {
                dest.renameTo(backup)
            }
            try {
                if (root == staging) {
                    if (!staging.renameTo(dest)) throw PluginException(PluginError.IO)
                } else {
                    if (!root.renameTo(dest)) throw PluginException(PluginError.IO)
                }
            } catch (t: Throwable) {
                dest.deleteRecursively()
                backup?.renameTo(dest)
                throw t
            }
            backup?.deleteRecursively()
            if (root != staging) staging.deleteRecursively()
            File(dest, INSTALLED).writeText(System.currentTimeMillis().toString())
            File(dest, DISABLED).delete()
            removeGrammars(context, manifest.id)
            copyGrammars(context, manifest.id, dest)
            StgxRegistry.reload(context)
            val installed = read(dest) ?: throw PluginException(PluginError.INVALID_MANIFEST)
            PluginRuntime.reload(context)
            return installed
        } catch (t: Throwable) {
            if (staging.exists()) staging.deleteRecursively()
            throw t
        }
    }

    fun uninstall(context: Context, id: String) {
        val dir = File(pluginsDir(context), id)
        if (dir.parentFile?.canonicalFile == pluginsDir(context).canonicalFile) dir.deleteRecursively()
        removeGrammars(context, id)
        StgxRegistry.reload(context)
        PluginRuntime.reload(context)
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        val dir = File(pluginsDir(context), id)
        if (!dir.isDirectory) return
        if (enabled) {
            File(dir, DISABLED).delete()
            copyGrammars(context, id, dir)
        } else {
            File(dir, DISABLED).writeText("")
            removeGrammars(context, id)
        }
        StgxRegistry.reload(context)
        PluginRuntime.reload(context)
    }

    private fun read(dir: File): InstalledPlugin? {
        val manifestFile = File(dir, "manifest.json")
        if (!manifestFile.isFile) return null
        val manifest = runCatching { PluginJson.manifest(manifestFile.readText()) }.getOrNull() ?: return null
        val enabled = !File(dir, DISABLED).exists()
        val texts = if (enabled) runCatching { PluginJson.strings(File(dir, "strings.json").readText()) }.getOrDefault(emptyMap()) else emptyMap()
        val ui = if (enabled) runCatching { PluginJson.ui(File(dir, "ui.json").readText()) }.getOrNull() else null
        val actions = if (enabled) runCatching { PluginJson.actions(File(dir, "actions.json").readText()) }.getOrNull() else null
        val installedAt = File(dir, INSTALLED).takeIf { it.isFile }?.readText()?.toLongOrNull() ?: dir.lastModified()
        return InstalledPlugin(
            manifest = manifest,
            dir = dir,
            enabled = enabled,
            texts = texts,
            ui = ui,
            actions = actions ?: PluginActions(),
            grammars = grammarFiles(dir),
            installedAt = installedAt,
        )
    }

    private fun readManifest(source: File): PluginManifest {
        val zip = try {
            ZipFile(source)
        } catch (e: IOException) {
            throw PluginException(PluginError.INVALID_ARCHIVE, e)
        }
        zip.use {
            val names = it.entries().asSequence()
                .map { entry -> entry.name.replace('\\', '/').trimStart('/') }
                .filter { name -> name.endsWith("/manifest.json") || name == "manifest.json" }
                .toList()
            val name = when {
                "manifest.json" in names -> "manifest.json"
                names.size == 1 && names[0].count { c -> c == '/' } == 1 -> names[0]
                else -> throw PluginException(PluginError.MISSING_MANIFEST)
            }
            val entry = it.getEntry(name) ?: throw PluginException(PluginError.MISSING_MANIFEST)
            if (entry.size > MAX_MANIFEST_BYTES) throw PluginException(PluginError.TOO_LARGE)
            val text = it.getInputStream(entry).use { input -> input.readBytes().toString(Charsets.UTF_8) }
            if (text.length > MAX_MANIFEST_BYTES) throw PluginException(PluginError.TOO_LARGE)
            return runCatching { PluginJson.manifest(text) }
                .getOrElse { failure -> throw PluginException(PluginError.INVALID_MANIFEST, failure) }
        }
    }

    private fun extract(source: File, staging: File) {
        staging.mkdirs()
        var total = 0L
        var count = 0
        val buffer = ByteArray(8192)
        try {
            ZipInputStream(source.inputStream().buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (++count > MAX_ENTRIES) throw PluginException(PluginError.TOO_LARGE)
                    val name = entry.name.replace('\\', '/').trimStart('/')
                    if (name.isBlank() || name.split('/').any { it == ".." || it.isEmpty() }) {
                        if (!entry.isDirectory) throw PluginException(PluginError.UNSAFE_PATH)
                        zip.closeEntry()
                        continue
                    }
                    val out = File(staging, name)
                    if (entry.isDirectory) {
                        out.mkdirs()
                        zip.closeEntry()
                        continue
                    }
                    out.parentFile?.mkdirs()
                    out.outputStream().use { sink ->
                        while (true) {
                            val read = zip.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_ARCHIVE_BYTES) throw PluginException(PluginError.TOO_LARGE)
                            sink.write(buffer, 0, read)
                        }
                    }
                    zip.closeEntry()
                }
            }
        } catch (e: PluginException) {
            throw e
        } catch (e: IOException) {
            throw PluginException(PluginError.INVALID_ARCHIVE, e)
        }
    }

    private fun locateRoot(staging: File): File? {
        if (File(staging, "manifest.json").isFile) return staging
        val children = staging.listFiles()?.filter { it.isDirectory }.orEmpty()
        if (children.size == 1 && File(children.first(), "manifest.json").isFile) return children.first()
        return null
    }

    private fun grammarFiles(dir: File): List<File> {
        val direct = dir.listFiles { f -> f.isFile && f.extension.equals("stgx", true) }.orEmpty().toList()
        val nested = File(dir, "grammars").listFiles { f -> f.isFile && f.extension.equals("stgx", true) }.orEmpty().toList()
        return direct + nested
    }

    private fun copyGrammars(context: Context, id: String, dir: File) {
        val target = File(context.filesDir, GRAMMAR_DIR).apply { mkdirs() }
        grammarFiles(dir).forEach { source ->
            val safe = source.name.replace(Regex("[^A-Za-z0-9._-]"), "_")
            runCatching { source.copyTo(File(target, "${id}__$safe"), overwrite = true) }
        }
    }

    private fun removeGrammars(context: Context, id: String) {
        File(context.filesDir, GRAMMAR_DIR).listFiles { f -> f.name.startsWith("${id}__") }?.forEach { it.delete() }
    }
}
