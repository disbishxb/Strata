package dev.cluvex.strata.feature.plugin

import android.content.Context
import android.content.Intent
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.open.Opener
import dev.cluvex.strata.core.plugin.PluginOpen
import dev.cluvex.strata.core.plugin.PluginRuntime
import dev.cluvex.strata.core.util.IntentUtils
import java.util.Locale

object PluginBackend {
    fun open(context: Context, item: FileItem, handler: PluginOpen, builtIn: (Opener) -> Unit): Boolean {
        return when (handler.type.lowercase(Locale.ROOT)) {
            "builtin" -> {
                val opener = handler.opener?.let { raw ->
                    runCatching { Opener.valueOf(raw.uppercase(Locale.ROOT)) }.getOrNull()
                } ?: return false
                builtIn(opener)
                true
            }
            "intent" -> {
                val uri = IntentUtils.contentUri(context, item) ?: return false
                val intent = Intent(handler.action?.takeIf { it.isNotBlank() } ?: Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, handler.mime?.takeIf { it.isNotBlank() } ?: IntentUtils.mimeType(item))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    handler.targetPackage?.takeIf { it.isNotBlank() }?.let { setPackage(it) }
                }
                runCatching { context.startActivity(intent) }.isSuccess
            }
            else -> false
        }
    }

    fun handlerFor(extension: String): PluginOpen? = PluginRuntime.openFor(extension)
}
