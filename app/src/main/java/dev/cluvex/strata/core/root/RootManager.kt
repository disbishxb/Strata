package dev.cluvex.strata.core.root

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import com.topjohnwu.superuser.nio.FileSystemManager
import dev.cluvex.strata.core.fs.FileAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

enum class RootState { UNKNOWN, GRANTED, DENIED }

enum class RootFlavor { NONE, MAGISK, KERNELSU, APATCH, UNKNOWN }

object RootManager {

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var remoteFs: FileSystemManager? = null

    private val bindMutex = Mutex()
    private val _state = MutableStateFlow(RootState.UNKNOWN)
    val state: StateFlow<RootState> = _state.asStateFlow()

    @Volatile
    var flavor: RootFlavor = RootFlavor.NONE
        private set

    const val DEFAULT_SU_COMMAND = "su"

    @Volatile
    private var suCommand: String = DEFAULT_SU_COMMAND

    fun setSuCommand(command: String) {
        suCommand = command.trim().ifEmpty { DEFAULT_SU_COMMAND }
    }

    fun currentSuCommand(): String = suCommand

    private fun tokens(): List<String> {
        val out = ArrayList<String>()
        val current = StringBuilder()
        var quote: Char? = null
        for (ch in suCommand.trim()) {
            when {
                quote != null && ch == quote -> quote = null
                quote != null -> current.append(ch)
                ch == '\'' || ch == '"' -> quote = ch
                ch.isWhitespace() -> {
                    if (current.isNotEmpty()) { out += current.toString(); current.clear() }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) out += current.toString()
        return if (out.isEmpty()) listOf(DEFAULT_SU_COMMAND) else out
    }

    internal fun suProcess(script: String): Process {
        val base = tokens()
        val argv = if (base.any { it == "-c" }) base + script else base + listOf("-c", script)
        return ProcessBuilder(argv).start()
    }

    private class SimpleResult(out: List<String>, err: List<String>, code: Int) : Shell.Result() {
        private val outLines = out
        private val errLines = err
        private val exitCode = code
        override fun getOut(): MutableList<String> = outLines.toMutableList()
        override fun getErr(): MutableList<String> = errLines.toMutableList()
        override fun getCode(): Int = exitCode
    }

    private fun runProcess(script: String): Shell.Result = runCatching {
        val process = suProcess(script)
        val out = StringBuilder()
        val err = StringBuilder()
        val outThread = Thread { process.inputStream.bufferedReader().use { it.forEachLine { line -> synchronized(out) { out.append(line).append('\n') } } } }
        val errThread = Thread { process.errorStream.bufferedReader().use { it.forEachLine { line -> synchronized(err) { err.append(line).append('\n') } } } }
        outThread.start()
        errThread.start()
        val code = process.waitFor()
        outThread.join(2000)
        errThread.join(2000)
        SimpleResult(out.toString().lines().dropLastWhile { it.isEmpty() }, err.toString().lines().dropLastWhile { it.isEmpty() }, code)
    }.getOrElse { Shell.cmd("").exec() }

    val isGranted: Boolean get() = _state.value == RootState.GRANTED

    fun init(context: Context) {
        appContext = context.applicationContext
        Shell.enableVerboseLogging = false
        Shell.setDefaultBuilder(
            Shell.Builder.create()
                .setFlags(Shell.FLAG_MOUNT_MASTER)
                .setTimeout(20),
        )
    }

    fun reset() {
        remoteFs = null
        flavor = RootFlavor.NONE
        _state.value = RootState.UNKNOWN
    }

    suspend fun request(): Boolean = withContext(Dispatchers.IO) {
        val execGranted = probeSuExec()
        if (execGranted) {
            flavor = detectFlavor()
            _state.value = RootState.GRANTED
            return@withContext true
        }
        val libsuGranted = runCatching { Shell.getShell().isRoot }.getOrDefault(false)
        if (libsuGranted) {
            flavor = detectFlavor()
            _state.value = RootState.GRANTED
            return@withContext true
        }

        flavor = detectFlavor()
        _state.value = RootState.DENIED
        false
    }

    private fun probeSuExec(): Boolean = runCatching {
        val process = suProcess("id")
        val out = process.inputStream.bufferedReader().use { it.readText() }
        val err = process.errorStream.bufferedReader().use { it.readText() }
        val finished = process.waitFor(3, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            return@runCatching false
        }
        val text = out + "\n" + err
        process.exitValue() == 0 && text.contains("uid=0")
    }.getOrDefault(false)

    private fun detectFlavor(): RootFlavor {
        // KernelSU
        if (File("/data/adb/ksud").exists() ||
            File("/data/adb/ksu").exists() ||
            File("/system/bin/ksud").exists()
        ) return RootFlavor.KERNELSU

        // APatch
        if (File("/data/adb/apd").exists() ||
            File("/data/adb/ap").exists() ||
            File("/data/adb/ap/su_path").exists()
        ) return RootFlavor.APATCH

        // Magisk
        if (File("/data/adb/magisk").exists() ||
            File("/data/adb/magisk.db").exists()
        ) return RootFlavor.MAGISK

        return if (probeSuExec()) RootFlavor.UNKNOWN else RootFlavor.NONE
    }

    suspend fun access(): RootFileAccess? = fileSystem()?.let { RootFileAccess(it) }

    private suspend fun fileSystem(): FileSystemManager? {
        remoteFs?.let { return it }
        if (!request()) return null
        return bindMutex.withLock { remoteFs ?: bind()?.also { remoteFs = it } }
    }

    private suspend fun bind(): FileSystemManager? {
        val ctx = appContext ?: return null
        return withContext(Dispatchers.Main) {
            withTimeoutOrNull(20_000) {
                suspendCancellableCoroutine { cont ->
                    val connection = object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                            val fs = service?.let { runCatching { FileSystemManager.getRemote(it) }.getOrNull() }
                            if (cont.isActive) cont.resume(fs)
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            remoteFs = null
                        }
                    }
                    RootService.bind(Intent(ctx, StrataRootService::class.java), connection)
                }
            }
        }
    }

    suspend fun copyFileToCache(srcPath: String, destFile: File): Boolean = withContext(Dispatchers.IO) {
        val fs = fileSystem()
        if (fs != null) {
            runCatching {
                val src = fs.getFile(srcPath)
                if (!src.exists()) return@runCatching false
                val dest = fs.getFile(destFile.absolutePath)
                val input = src.newInputStream()
                val output = dest.newOutputStream(false)
                input.use { i ->
                    output.use { o ->
                        i.copyTo(o)
                    }
                }
                return@runCatching destFile.exists() && destFile.length() > 0
            }.getOrDefault(false)
        } else {
            runCatching {
                Shell.cmd("cat \"$srcPath\" > \"${destFile.absolutePath}\"").exec()
                destFile.exists() && destFile.length() > 0
            }.getOrDefault(false)
        }
    }

    suspend fun exec(vararg commands: String): Shell.Result = withContext(Dispatchers.IO) {
        if (suCommand == DEFAULT_SU_COMMAND) Shell.cmd(*commands).exec()
        else runProcess(commands.joinToString("\n"))
    }

    fun execSync(command: String): Shell.Result =
        if (suCommand == DEFAULT_SU_COMMAND) Shell.cmd(command).exec() else runProcess(command)

    suspend fun accessIf(needsRoot: Boolean, rootEnabled: Boolean): FileAccess? =
        if (needsRoot && rootEnabled) access() else null
}