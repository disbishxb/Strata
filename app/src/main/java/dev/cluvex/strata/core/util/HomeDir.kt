package dev.cluvex.strata.core.util

import android.os.Environment
import android.system.Os
import android.system.OsConstants
import java.io.File

object HomeDir {
    fun ensure(filesDir: File): File {
        val home = File(filesDir, "home")
        val target = Environment.getExternalStorageDirectory() ?: File("/sdcard")
        if (isSymlink(home)) return home
        if (!home.exists()) {
            if (!symlink(home, target)) home.mkdirs()
            return home
        }
        if (home.isDirectory && home.list().isNullOrEmpty() && home.delete()) {
            if (symlink(home, target)) return home
            home.mkdirs()
            return home
        }
        val inside = File(home, "sdcard")
        if (!inside.exists() && !isSymlink(inside)) symlink(inside, target)
        return home
    }

    fun path(filesDir: File): String = runCatching { ensure(filesDir).canonicalPath }
        .getOrElse { File(filesDir, "home").absolutePath }

    private fun isSymlink(file: File): Boolean = runCatching {
        (Os.lstat(file.path).st_mode and OsConstants.S_IFMT) == OsConstants.S_IFLNK
    }.getOrDefault(false)

    private fun symlink(link: File, target: File): Boolean = runCatching {
        Os.symlink(target.path, link.path)
        true
    }.getOrDefault(false)
}
