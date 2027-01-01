package dev.cluvex.strata.core.util

import android.app.AppOpsManager
import android.graphics.Bitmap
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import dev.cluvex.strata.MainActivity
import dev.cluvex.strata.R

enum class ShortcutIcon(@DrawableRes val res: Int, @StringRes val label: Int) {
    DEFAULT(R.mipmap.ic_launcher, R.string.shortcut_icon_default),
    FOLDER(R.drawable.ic_shortcut_folder, R.string.shortcut_icon_folder),
    FILE(R.drawable.ic_shortcut_file, R.string.shortcut_icon_file),
    STAR(R.drawable.ic_shortcut_star, R.string.shortcut_icon_star),
    LINK(R.drawable.ic_shortcut_link, R.string.shortcut_icon_link),
    TERMINAL(R.drawable.ic_shortcut_terminal, R.string.shortcut_icon_terminal),
    EDIT(R.drawable.ic_shortcut_edit, R.string.shortcut_icon_edit),
    FILE_KIND(R.mipmap.ic_launcher, R.string.shortcut_icon_file_kind),
}

/** Pinned home-screen shortcuts, app-icon shortcuts and their platform permission helpers. */
object Shortcuts {

    const val EXTRA_SHORTCUT_PATH = "strata_shortcut_path"
    const val EXTRA_SHORTCUT_NAME = "strata_shortcut_name"
    const val EXTRA_SHORTCUT_ACTION = "strata_shortcut_action"
    private const val EXTRA_SHORTCUT_ICON = "strata_shortcut_icon"
    const val ACTION_OPEN = "open"
    const val ACTION_LOCATE = "locate"
    const val ACTION_TEXT = "text"
    const val ACTION_HEX = "hex"
    private const val ACTION_SHORTCUT_RESULT = "dev.cluvex.strata.action.SHORTCUT_RESULT"
    private const val MIUI_INSTALL_SHORTCUT_OP = 10017

    sealed interface Result {
        data object Requested : Result
        data object Added : Result
        data object PermissionDenied : Result
        data object Unsupported : Result
        data class Failed(val message: String?) : Result
    }

    fun isXiaomi(): Boolean {
        val brand = (Build.MANUFACTURER + " " + Build.BRAND).lowercase()
        return brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") || brand.contains("hyper")
    }

    /**
     * HyperOS gates pin-shortcut requests behind a custom AppOps entry; when
     * disabled the framework returns true but silently drops the request.
     */
    fun miuiShortcutAllowed(context: Context): Boolean {
        if (!isXiaomi() || Build.VERSION.SDK_INT < 26) return true
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return true
        return runCatching {
            val method = AppOpsManager::class.java.getMethod(
                "checkOpNoThrow",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                String::class.java,
            )
            val mode = method.invoke(ops, MIUI_INSTALL_SHORTCUT_OP, Process.myUid(), context.packageName) as Int
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(true)
    }

    fun openPermissionSettings(context: Context) {
        val miui = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
            setClassName(
                "com.miui.securitycenter",
                "com.miui.permcenter.permissions.PermissionsEditorActivity",
            )
            putExtra("extra_pkgname", context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching { context.startActivity(miui) }.isSuccess
        if (opened) return
        val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(details) }
    }

    private fun intent(context: Context, path: String, name: String, action: String, icon: ShortcutIcon): Intent =
        Intent(context, MainActivity::class.java).apply {
            setAction(Intent.ACTION_VIEW)
            putExtra(EXTRA_SHORTCUT_PATH, path)
            putExtra(EXTRA_SHORTCUT_NAME, name)
            putExtra(EXTRA_SHORTCUT_ACTION, action)
            putExtra(EXTRA_SHORTCUT_ICON, icon.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

    private fun shortcut(
        context: Context,
        id: String,
        path: String,
        name: String,
        action: String,
        icon: ShortcutIcon,
        bitmap: Bitmap?,
    ): ShortcutInfoCompat {
        val iconCompat = if (bitmap != null) IconCompat.createWithBitmap(bitmap) else {
            runCatching { IconCompat.createWithResource(context, icon.res) }.getOrNull()
                ?: IconCompat.createWithResource(context, R.mipmap.ic_launcher)
        }
        return ShortcutInfoCompat.Builder(context, id)
            .setShortLabel(name.take(40))
            .setLongLabel(name.take(80))
            .setIcon(iconCompat)
            .setIntent(intent(context, path, name, action, icon))
            .build()
    }

    /** App-icon menu shortcut (dynamic shortcut; API 25+). */
    fun createIconShortcut(
        context: Context,
        path: String,
        name: String,
        action: String,
        icon: ShortcutIcon,
        bitmap: Bitmap? = null,
    ): Result {
        if (Build.VERSION.SDK_INT < 25) return Result.Unsupported
        val id = shortcutId(path, action, icon)
        val info = shortcut(context, id, path, name, action, icon, bitmap)
        val existing = runCatching {
            ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_DYNAMIC)
        }.getOrDefault(emptyList()).filter { it.id != id }
        val max = runCatching { ShortcutManagerCompat.getMaxShortcutCountPerActivity(context) }
            .getOrDefault(5).coerceAtLeast(1)
        val list = (existing + info).takeLast(max)
        return runCatching {
            if (ShortcutManagerCompat.setDynamicShortcuts(context, list)) Result.Added else Result.Failed(null)
        }.getOrElse { Result.Failed(it.message) }
    }

    fun create(
        context: Context,
        path: String,
        name: String,
        action: String = ACTION_OPEN,
        icon: ShortcutIcon = ShortcutIcon.DEFAULT,
        bitmap: Bitmap? = null,
    ): Result {
        if (Build.VERSION.SDK_INT < 26) {
            return if (ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
                createFromLegacy(context, path, name, action, icon, bitmap)
            } else {
                Result.Unsupported
            }
        }
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return Result.Unsupported
        if (!miuiShortcutAllowed(context)) return Result.PermissionDenied
        val id = shortcutId(path, action, icon)
        val shortcut = shortcut(context, id, path, name, action, icon, bitmap)
        val flags = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
        val callback = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            Intent(context, ShortcutResultReceiver::class.java).setAction(ACTION_SHORTCUT_RESULT),
            flags,
        )
        return runCatching {
            if (ShortcutManagerCompat.requestPinShortcut(context, shortcut, callback.intentSender)) Result.Requested
            else Result.Failed(null)
        }.getOrElse { Result.Failed(it.message) }
    }

    fun shortcutId(
        path: String,
        action: String = ACTION_OPEN,
        icon: ShortcutIcon = ShortcutIcon.DEFAULT,
    ): String = "strata-${path.hashCode()}-$action-${icon.name}"

    fun isPinned(
        context: Context,
        path: String,
        action: String = ACTION_OPEN,
        icon: ShortcutIcon = ShortcutIcon.DEFAULT,
    ): Boolean {
        if (Build.VERSION.SDK_INT < 26) return false
        val id = shortcutId(path, action, icon)
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return false
        return runCatching { manager.pinnedShortcuts.any { it.id == id } }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    fun createFromLegacy(
        context: Context,
        path: String,
        name: String,
        action: String = ACTION_OPEN,
        icon: ShortcutIcon = ShortcutIcon.DEFAULT,
        bitmap: Bitmap? = null,
    ): Result {
        val shortcut = Intent("com.android.launcher.action.INSTALL_SHORTCUT").apply {
            putExtra(Intent.EXTRA_SHORTCUT_INTENT, intent(context, path, name, action, icon))
            putExtra(Intent.EXTRA_SHORTCUT_NAME, name.take(40))
            if (bitmap != null) {
                putExtra(Intent.EXTRA_SHORTCUT_ICON, bitmap)
            } else {
                putExtra(
                    Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                    Intent.ShortcutIconResource.fromContext(context, icon.res),
                )
            }
            putExtra("duplicate", false)
        }
        return runCatching {
            context.sendBroadcast(shortcut)
            Result.Requested
        }.getOrElse { Result.Failed(it.message) }
    }


    data class Entry(
        val id: String,
        val label: String,
        val path: String,
        val action: String,
        val icon: ShortcutIcon,
        val dynamic: Boolean,
        val pinned: Boolean,
    )

    fun entries(context: Context): List<Entry> {
        if (Build.VERSION.SDK_INT < 25) return emptyList()
        val dynamic = runCatching {
            ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_DYNAMIC)
        }.getOrDefault(emptyList())
        val pinned = runCatching {
            ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_PINNED)
        }.getOrDefault(emptyList())
        val dynamicIds = dynamic.map { it.id }.toSet()
        val pinnedIds = pinned.map { it.id }.toSet()
        return (dynamic + pinned).distinctBy { it.id }.map { info ->
            val intent = info.intent
            val path = intent?.getStringExtra(EXTRA_SHORTCUT_PATH).orEmpty()
            val action = intent?.getStringExtra(EXTRA_SHORTCUT_ACTION) ?: ACTION_OPEN
            val iconName = intent?.getStringExtra(EXTRA_SHORTCUT_ICON)
            val icon = ShortcutIcon.entries.firstOrNull { it.name == iconName } ?: ShortcutIcon.DEFAULT
            Entry(
                id = info.id,
                label = (info.shortLabel ?: info.longLabel ?: path).toString(),
                path = path,
                action = action,
                icon = icon,
                dynamic = info.id in dynamicIds,
                pinned = info.id in pinnedIds,
            )
        }
    }

    fun remove(context: Context, id: String) {
        runCatching { ShortcutManagerCompat.removeDynamicShortcuts(context, listOf(id)) }
        if (Build.VERSION.SDK_INT >= 25) {
            runCatching {
                ShortcutManagerCompat.disableShortcuts(
                    context,
                    listOf(id),
                    context.getString(R.string.shortcuts_manager_deleted),
                )
            }
        }
    }

    fun removeAll(context: Context) {
        entries(context).forEach { remove(context, it.id) }
    }
}

class ShortcutResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching {
            Toast.makeText(context.applicationContext, context.getString(R.string.shortcut_created), Toast.LENGTH_SHORT).show()
        }
    }
}
