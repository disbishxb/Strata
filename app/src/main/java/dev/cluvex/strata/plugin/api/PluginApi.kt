package dev.cluvex.strata.plugin.api

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import java.io.File

/**
 * Entry point of a code plugin. The class named by the manifest's `entry`
 * field must implement this interface and have a public no-argument
 * constructor.
 */
interface StrataPlugin {
    fun onLoad(host: PluginHost)

    fun onUninstall(host: PluginHost) {}
}

interface PluginHost {
    val pluginId: String
    val context: Context

    fun registerFileOpener(extensions: List<String>, priority: Int = 0, opener: PluginFileOpener)

    fun registerScreen(screen: PluginScreen)

    fun registerMenuEntry(entry: PluginMenuEntry)

    fun overrideText(resourceName: String, value: String)

    fun setAccent(color: Int)

    fun setWallpaperColors(enabled: Boolean)

    fun openScreen(screenId: String, args: Bundle? = null): Boolean

    fun showMessage(text: String)

    fun dataDir(): File

    fun pluginDir(): File

    fun pick(
        mode: PluginPickMode = PluginPickMode.FILE,
        mime: String = "*/*",
        initialPath: String? = null,
        suggestedName: String? = null,
        onResult: (PluginPickResult?) -> Unit,
    ): Boolean

    fun pickFile(
        mime: String = "*/*",
        initialPath: String? = null,
        onResult: (PluginPickResult?) -> Unit,
    ): Boolean = pick(PluginPickMode.FILE, mime, initialPath, null, onResult)

    fun pickFiles(
        mime: String = "*/*",
        initialPath: String? = null,
        onResult: (PluginPickResult?) -> Unit,
    ): Boolean = pick(PluginPickMode.FILES, mime, initialPath, null, onResult)

    fun pickDirectory(
        initialPath: String? = null,
        onResult: (PluginPickResult?) -> Unit,
    ): Boolean = pick(PluginPickMode.DIRECTORY, "*/*", initialPath, null, onResult)

    fun saveFile(
        suggestedName: String,
        mime: String = "*/*",
        initialPath: String? = null,
        onResult: (PluginPickResult?) -> Unit,
    ): Boolean = pick(PluginPickMode.SAVE, mime, initialPath, suggestedName, onResult)

    fun startTask(title: String, cancellable: Boolean = true, onCancel: () -> Unit = {}): PluginTask

    fun hasNotificationPermission(): Boolean

    fun requestNotificationPermission(onResult: (Boolean) -> Unit): Boolean
}

enum class PluginPickMode { FILE, FILES, DIRECTORY, SAVE }

data class PluginPickResult(
    val mode: PluginPickMode,
    val paths: List<String>,
    val uris: List<Uri>,
) {
    val uri: Uri? get() = uris.firstOrNull()
}

interface PluginTask {
    val id: Long

    fun update(
        title: String? = null,
        detail: String? = null,
        fraction: Float? = null,
        indeterminate: Boolean? = null,
    )

    fun setProgress(done: Long, total: Long, detail: String = "")

    fun hide(notify: Boolean = true)

    fun show()

    fun finish()
}

class PluginFile(
    val name: String,
    val path: String?,
    val uri: Uri?,
    val mime: String,
    val size: Long,
)

fun interface PluginFileOpener {
    /** Return true when the plugin handled the file itself. */
    fun open(host: PluginHost, file: PluginFile): Boolean
}

interface PluginScreen {
    val id: String
    val title: String

    fun createView(context: Context, args: Bundle?): View
}

data class PluginMenuEntry(
    val title: String,
    val screenId: String,
    val icon: String? = null,
    val arguments: Bundle? = null,
)
