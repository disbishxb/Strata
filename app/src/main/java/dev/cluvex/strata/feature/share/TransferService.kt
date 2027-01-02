package dev.cluvex.strata.feature.share

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.compose.runtime.*
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import dev.cluvex.strata.MainActivity
import dev.cluvex.strata.R
import dev.cluvex.strata.core.share.QuickTransfer
import dev.cluvex.strata.core.task.TaskBoard
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.io.File
import java.util.UUID

internal object TransferSession {
    const val OPEN = "dev.cluvex.strata.OPEN_TRANSFER"
    val navigation = Channel<Boolean>(Channel.CONFLATED)
    var current by mutableStateOf<TransferRun?>(null)
        private set

    fun acquire(context: Context): TransferRun = current ?: TransferRun(context.applicationContext).also { current = it }

    fun release(run: TransferRun) {
        if (current === run) current = null
    }

    fun open(intent: Intent?) {
        if (intent?.action == OPEN && current != null) navigation.trySend(true)
    }
}

internal class TransferRun(private val app: Context) {
    private val prefs = app.getSharedPreferences("quick_transfer", Context.MODE_PRIVATE)
    val defaultFolder = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "Strata/QuickTransfer").absolutePath
    var folder by mutableStateOf(prefs.getString("folder", null) ?: defaultFolder)
        private set
    val transfer = QuickTransfer(app, File(folder))
    val cache = File(app.cacheDir, "quick-transfer/${UUID.randomUUID()}")
    var selection by mutableStateOf(emptyList<File>())
    private val window = TransferWindow(app)
    private var screens = 0
    private var started = false
    private var task: Long? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val title = app.getString(R.string.quick_transfer_title)
    private var previous = ""
    private val active get() = transfer.status.value in listOf("waiting", "sending", "receiving")

    fun choose(path: String) {
        if (transfer.changeDirectory(File(path))) {
            folder = path
            prefs.edit().putString("folder", path.takeUnless { it == defaultFolder }).apply()
        }
    }

    fun attach() {
        screens++
        window.hide()
        start()
    }

    fun detach() {
        screens--
        stopIfIdle()
    }

    fun float(): Boolean {
        if (!window.show {
                window.hide()
                stopIfIdle()
            }) {
            stopIfIdle()
            return false
        }
        start()
        return true
    }

    private fun start() {
        if (started) return
        started = true
        transfer.start()
        runCatching { ContextCompat.startForegroundService(app, Intent(app, TransferService::class.java)) }
        scope.launch {
            while (isActive) {
                refresh()
                delay(300)
            }
        }
    }

    fun description(): String {
        val incoming = transfer.incoming.value
        val label = when (transfer.status.value) {
            "sending" -> R.string.quick_transfer_status_sending
            "receiving" -> R.string.quick_transfer_status_receiving
            "waiting" -> if (incoming == null) R.string.quick_transfer_status_waiting_send else R.string.quick_transfer_incoming_title
            "error" -> R.string.quick_transfer_status_error
            "done" -> R.string.quick_transfer_status_done
            "cancelled" -> R.string.quick_transfer_status_cancelled
            else -> R.string.quick_transfer_status_ready
        }
        return app.getString(label) + when {
            incoming != null -> " · ${incoming.host}"
            transfer.status.value in listOf("sending", "receiving") -> " · ${(100 * transfer.progress.value).toInt()}%"
            else -> ""
        }
    }

    private fun refresh() {
        if (active && task == null) {
            task = TaskBoard.register(app, title, onCancel = transfer::cancel)
            TaskBoard.hide(requireNotNull(task), notify = false)
        } else if (!active) {
            task?.let { TaskBoard.finish(it) }
            task = null
        }
        val detail = description()
        if (previous != detail) {
            previous = detail
            task?.let { id ->
                TaskBoard.update(id) { state ->
                    if (state.cancelling) state else state.copy(detail = detail, fraction = transfer.progress.value,
                        indeterminate = transfer.status.value == "waiting")
                }
            }
            TransferService.update(app, detail)
        }
        window.render(detail, active, transfer)
        stopIfIdle()
    }

    fun owns(id: Long) = task == id

    private fun stopIfIdle() {
        if (screens == 0 && !window.visible && !active) stop()
    }

    fun stop() {
        if (TransferSession.current !== this) return
        scope.cancel()
        window.hide()
        task?.let { TaskBoard.finish(it) }
        transfer.close()
        TransferSession.release(this)
        app.stopService(Intent(app, TransferService::class.java))
        java.util.concurrent.ForkJoinPool.commonPool().execute { cache.deleteRecursively() }
    }
}

class TransferService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val run = TransferSession.current
        ServiceCompat.startForeground(this, ID, notification(this, run?.description().orEmpty()),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        if (run == null) stopSelf(startId)
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        TransferSession.current?.stop()
        stopSelf()
    }

    companion object {
        private const val ID = 45328
        private const val CHANNEL = "quick_transfer"
        fun update(context: Context, text: String) {
            runCatching { context.getSystemService(NotificationManager::class.java).notify(ID, notification(context, text)) }
        }

        private fun notification(context: Context, detail: String): Notification {
            val title = context.getString(R.string.quick_transfer_title)
            if (Build.VERSION.SDK_INT >= 26) {
                context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                    NotificationChannel(CHANNEL, title, NotificationManager.IMPORTANCE_LOW))
            }
            val open = PendingIntent.getActivity(context, ID, openTransferIntent(context), PendingIntent.FLAG_IMMUTABLE)
            return NotificationCompat.Builder(context, CHANNEL)
                .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                .setSmallIcon(R.drawable.ic_stat_share)
                .setContentTitle(title).setContentText(detail)
                .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).build()
        }
    }
}

internal fun openTransferIntent(context: Context) = Intent(context, MainActivity::class.java)
    .setAction(TransferSession.OPEN)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
