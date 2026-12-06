package dev.cluvex.strata.core.plugin

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import dev.cluvex.strata.core.model.AppearancePrefs
import java.io.File
import java.util.Locale

object PluginRuntime {
    data class SplashSpec(
        val title: String?,
        val subtitle: String?,
        val color: Int?,
        val image: File?,
        val sound: File?,
        val durationMs: Int,
    )

    data class Shortcut(
        val pluginId: String,
        val title: String,
        val url: String,
        val icon: String?,
    )

    private data class Snapshot(
        val text: Map<String, String> = emptyMap(),
        val accent: Int? = null,
        val wallpaperColors: Boolean? = null,
        val splash: SplashSpec? = null,
        val open: Map<String, PluginOpen> = emptyMap(),
        val hiddenDrawer: Set<String> = emptySet(),
        val hiddenSettings: Set<String> = emptySet(),
        val shortcuts: List<Shortcut> = emptyList(),
    )

    @Volatile
    private var snapshot = Snapshot()

    private val textCache = HashMap<Int, String>()

    @Synchronized
    fun reload(context: Context) {
        val plugins = runCatching { PluginStore.list(context).filter { it.enabled } }.getOrDefault(emptyList())
        val text = LinkedHashMap<String, String>()
        var accent: Int? = null
        var wallpaper: Boolean? = null
        var splash: SplashSpec? = null
        val open = LinkedHashMap<String, PluginOpen>()
        val hiddenDrawer = LinkedHashSet<String>()
        val hiddenSettings = LinkedHashSet<String>()
        val shortcuts = ArrayList<Shortcut>()
        for (plugin in plugins) {
            plugin.texts.forEach { (key, value) ->
                if (key.isNotBlank() && value.length <= 20_000) text[normalizeTextKey(key)] = value
            }
            plugin.ui?.accent?.let { raw -> accent = parseColor(raw) ?: accent }
            plugin.ui?.wallpaperColors?.let { wallpaper = it }
            if (splash == null) splash = splashOf(plugin)
            plugin.ui?.hideDrawer?.forEach { hiddenDrawer += it.trim().uppercase(Locale.ROOT) }
            plugin.ui?.hideSettings?.forEach { hiddenSettings += it.trim().uppercase(Locale.ROOT) }
            plugin.ui?.shortcuts?.forEach { shortcut ->
                if (shortcut.title.isBlank() || shortcut.url.isBlank()) return@forEach
                shortcuts += Shortcut(
                    pluginId = plugin.id,
                    title = shortcut.title.take(80),
                    url = shortcut.url,
                    icon = shortcut.icon,
                )
            }
            plugin.actions.open.forEach { (extension, handler) ->
                val key = extension.trim().trimStart('.').lowercase(Locale.ROOT)
                if (key.isNotBlank()) open[key] = handler
            }
        }
        synchronized(textCache) { textCache.clear() }
        snapshot = Snapshot(text, accent, wallpaper, splash, open, hiddenDrawer, hiddenSettings, shortcuts)
    }

    fun appearance(prefs: AppearancePrefs): AppearancePrefs {
        val accent = snapshot.accent ?: return snapshot.wallpaperColors?.let { prefs.copy(wallpaperColors = it) } ?: prefs
        return prefs.copy(
            seed = accent,
            wallpaperColors = snapshot.wallpaperColors ?: false,
        )
    }

    fun openFor(extension: String): PluginOpen? {
        val key = extension.trim().trimStart('.').lowercase(Locale.ROOT)
        return snapshot.open[key] ?: snapshot.open["*"]
    }

    fun splash(): SplashSpec? = snapshot.splash

    fun isDrawerHidden(component: String): Boolean = component.uppercase(Locale.ROOT) in snapshot.hiddenDrawer

    fun isSettingsPageHidden(page: String): Boolean = page.uppercase(Locale.ROOT) in snapshot.hiddenSettings

    fun shortcuts(): List<Shortcut> = snapshot.shortcuts

    fun textFor(base: Resources, id: Int): String? {
        val text = snapshot.text
        if (text.isEmpty()) return null
        synchronized(textCache) { textCache[id]?.let { return it } }
        val name = runCatching { base.getResourceEntryName(id) }.getOrNull() ?: return null
        val value = text["string/$name"] ?: return null
        synchronized(textCache) { textCache[id] = value }
        return value
    }

    fun hasTextOverrides(context: Context): Boolean {
        val dirs = PluginStore.pluginsDir(context).listFiles()
            ?.filter { it.isDirectory && !it.name.startsWith(".") }
            .orEmpty()
        return dirs.any { dir ->
            !File(dir, ".disabled").exists() && runCatching {
                val file = File(dir, "strings.json")
                file.isFile && file.length() > 0 && PluginJson.strings(file.readText()).isNotEmpty()
            }.getOrDefault(false)
        }
    }

    private fun normalizeTextKey(key: String): String {
        val trimmed = key.trim()
        return when {
            trimmed.startsWith("string/") -> trimmed
            '/' in trimmed -> trimmed
            else -> "string/$trimmed"
        }
    }

    private fun splashOf(plugin: InstalledPlugin): SplashSpec? {
        val splash = plugin.ui?.splash ?: return null
        val safe = { name: String? ->
            name?.takeIf { it.isNotBlank() }?.let { child(plugin.dir, it) }
        }
        return SplashSpec(
            title = splash.title?.take(80),
            subtitle = splash.subtitle?.take(160),
            color = splash.color?.let(::parseColor),
            image = safe(splash.image)?.takeIf { it.isFile },
            sound = safe(splash.sound)?.takeIf { it.isFile },
            durationMs = splash.durationMs.coerceIn(600, 5_000),
        )
    }

    private fun child(dir: File, name: String): File? = runCatching {
        val file = File(dir, name).canonicalFile
        if (file.path.startsWith(dir.canonicalFile.path + File.separator)) file else null
    }.getOrNull()

    private fun parseColor(raw: String): Int? = runCatching { Color.parseColor(raw.trim()) }.getOrNull()

}
