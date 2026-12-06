package dev.cluvex.strata.core.plugin

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class PluginManifest(
    val id: String,
    val name: String,
    val version: String = "1.0",
    val author: String? = null,
    val description: String? = null,
    val credential: String,
    val api: Int = PluginManifest.API,
    val capabilities: List<String> = emptyList(),
) {
    val isOfficial: Boolean get() = credential.startsWith(OFFICIAL_PREFIX)

    companion object {
        const val API = 2
        const val OFFICIAL_PREFIX = "strata.official."
        private val ID = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")
        private val CREDENTIAL = Regex("[A-Za-z0-9][A-Za-z0-9._-]{3,127}")

        fun parse(text: String): PluginManifest {
            val manifest = PluginJson.json.decodeFromString<PluginManifest>(text)
            require(manifest.id.matches(ID)) { "id" }
            require(manifest.name.isNotBlank() && manifest.name.length <= 80) { "name" }
            require(manifest.version.isNotBlank() && manifest.version.length <= 32) { "version" }
            require(manifest.credential.matches(CREDENTIAL)) { "credential" }
            require(manifest.api in 1..API) { "api" }
            return manifest
        }
    }
}

@Serializable
data class PluginUi(
    val accent: String? = null,
    val wallpaperColors: Boolean? = null,
    val splash: PluginSplash? = null,
    val hideDrawer: List<String> = emptyList(),
    val hideSettings: List<String> = emptyList(),
    val shortcuts: List<PluginShortcut> = emptyList(),
)

@Serializable
data class PluginSplash(
    val title: String? = null,
    val subtitle: String? = null,
    val color: String? = null,
    val image: String? = null,
    val sound: String? = null,
    val durationMs: Int = 1800,
)

@Serializable
data class PluginShortcut(
    val title: String,
    val url: String,
    val icon: String? = null,
)

@Serializable
data class PluginActions(
    val open: Map<String, PluginOpen> = emptyMap(),
)

@Serializable
data class PluginOpen(
    val type: String,
    val opener: String? = null,
    val action: String? = null,
    @SerialName("package") val targetPackage: String? = null,
    val mime: String? = null,
)

object PluginJson {
    val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun manifest(text: String): PluginManifest = PluginManifest.parse(text)

    fun strings(text: String): Map<String, String> = runCatching {
        json.decodeFromString<Map<String, String>>(text)
    }.getOrDefault(emptyMap())

    fun ui(text: String): PluginUi? = runCatching { json.decodeFromString<PluginUi>(text) }.getOrNull()

    fun actions(text: String): PluginActions? = runCatching { json.decodeFromString<PluginActions>(text) }.getOrNull()

    fun manifestField(text: String, name: String): String? = runCatching {
        val root = json.parseToJsonElement(text) as? JsonObject ?: return null
        root[name]?.jsonPrimitive?.content
    }.getOrNull()
}
