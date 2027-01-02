package dev.cluvex.strata.feature.share

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.*
import android.widget.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.cluvex.strata.R
import dev.cluvex.strata.core.share.QuickTransfer

@Composable
internal fun TransferWindowButton(onShown: () -> Unit = {}) {
    val context = LocalContext.current
    fun show() {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, R.string.qt_permission, Toast.LENGTH_LONG).show()
        } else if (TransferSession.acquire(context).float()) {
            onShown()
            TransferSession.navigation.trySend(false)
        } else Toast.makeText(context, R.string.qt_failed, Toast.LENGTH_LONG).show()
    }
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { show() }
    fun requestWindow() {
        if (Settings.canDrawOverlays(context)) show()
        else runCatching {
            settings.launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
        }.onFailure { Toast.makeText(context, R.string.qt_failed, Toast.LENGTH_LONG).show() }
    }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { requestWindow() }
    IconButton(onClick = {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED && TransferSession.current == null) {
            notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else requestWindow()
    }) {
        Icon(Icons.Rounded.PictureInPictureAlt, stringResource(R.string.qt_float))
    }
}

internal class TransferWindow(private val context: Context) {
    private val manager = context.getSystemService(WindowManager::class.java)
    private var root: View? = null
    private lateinit var detail: TextView
    private lateinit var progress: ProgressBar
    private lateinit var cancel: Button
    val visible get() = root?.isAttachedToWindow == true
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()

    @Suppress("DEPRECATION")
    fun show(close: () -> Unit): Boolean {
        if (visible) return true
        val params = WindowManager.LayoutParams(
            minOf(dp(260), context.resources.displayMetrics.widthPixels),
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(96)
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
            elevation = dp(8).toFloat()
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat()
                setColor(Color.rgb(28, 36, 48))
            }
        }
        fun open() { context.startActivity(openTransferIntent(context)) }
        val title = TextView(context).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
            setText(R.string.quick_transfer_title)
            gravity = Gravity.CENTER_VERTICAL
            minHeight = dp(44)
            setOnClickListener { open() }
        }
        var dx = 0f
        var dy = 0f
        var moved = false
        title.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dx = params.x - event.rawX
                    dy = params.y - event.rawY
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val x = (event.rawX + dx).toInt()
                    val y = (event.rawY + dy).toInt()
                    if (moved || kotlin.math.abs(x - params.x) + kotlin.math.abs(y - params.y) > dp(5)) {
                        moved = true
                        val bounds = context.resources.displayMetrics
                        params.x = x.coerceIn(0, maxOf(0, bounds.widthPixels - panel.width))
                        params.y = y.coerceIn(0, maxOf(0, bounds.heightPixels - panel.height))
                        if (visible) manager.updateViewLayout(panel, params)
                    }
                }
                MotionEvent.ACTION_UP -> if (!moved) view.performClick()
            }
            true
        }
        val header = LinearLayout(context)
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(context).apply {
            text = "×"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = context.getString(R.string.common_close)
            setOnClickListener { close() }
        }, dp(44), dp(44))
        panel.addView(header)
        detail = TextView(context).apply { setTextColor(Color.rgb(190, 218, 255)) }
        panel.addView(detail)
        progress = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal)
        panel.addView(progress, -1, dp(12))
        fun button(label: Int, action: () -> Unit) = Button(context).apply {
            setText(label)
            isAllCaps = false
            setOnClickListener { action() }
        }
        panel.addView(button(R.string.qt_reopen) { open() })
        cancel = button(R.string.quick_transfer_cancel) { TransferSession.current?.transfer?.cancel() }
        panel.addView(cancel)
        return runCatching {
            manager.addView(panel, params)
            root = panel
            true
        }.getOrDefault(false)
    }

    fun render(text: String, active: Boolean, transfer: QuickTransfer) {
        if (!visible) return
        if (!Settings.canDrawOverlays(context)) {
            hide()
            return
        }
        detail.text = text
        progress.visibility = if (active) View.VISIBLE else View.GONE
        progress.isIndeterminate = transfer.status.value == "waiting"
        progress.progress = (100 * transfer.progress.value).toInt()
        cancel.visibility = progress.visibility
    }

    fun hide() {
        root?.let { runCatching { manager.removeViewImmediate(it) } }
        root = null
    }
}
