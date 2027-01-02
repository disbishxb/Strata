package dev.cluvex.strata.feature.share

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cluvex.strata.R
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.feature.picker.rememberStrataPicker
import dev.cluvex.strata.ui.asPath
import dev.cluvex.strata.ui.expressive.ExpressiveDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private fun isSiteLocalIpv4(value: String): Boolean {
    val parts = value.trim().split('.')
    if (parts.size != 4) return false
    val octets = parts.map { part ->
        if (part.isEmpty() || part.length > 3 || part.any { !it.isDigit() }) return false
        part.toIntOrNull() ?: return false
    }
    if (octets.any { it !in 0..255 }) return false
    val (a, b) = octets
    return a == 10 || (a == 172 && b in 16..31) || (a == 192 && b == 168)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuickTransferScreen(currentFolder: String?, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    BackHandler(onBack = onBack)

    val run = remember { TransferSession.acquire(app) }
    val receiveDir = run.folder
    var files by run::selection
    var manualIp by rememberSaveable { mutableStateOf("") }
    var ipInvalid by remember { mutableStateOf(false) }
    var ip by remember { mutableStateOf(LanAddress.current(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            ip = LanAddress.current(context)
        }
    }

    val transfer = run.transfer
    val notifications = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && app.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) notifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    }
    DisposableEffect(run) {
        run.attach()
        onDispose { run.detach() }
    }

    val peers by transfer.peers.collectAsStateWithLifecycle()
    val history by transfer.history.collectAsStateWithLifecycle()
    val incoming by transfer.incoming.collectAsStateWithLifecycle()
    val status by transfer.status.collectAsStateWithLifecycle()
    val progress by transfer.progress.collectAsStateWithLifecycle()
    val active = status == "waiting" || status == "sending" || status == "receiving"

    val filePicker = rememberStrataPicker { result ->
        val picked = result.paths.map(::File)
        val readable = picked.filter { it.isFile && it.canRead() }
        if (readable.size < picked.size) {
            scope.launch { snackbar.showSnackbar(context.getString(R.string.quick_transfer_unreadable)) }
        }
        val combined = (files + readable).distinctBy { it.absolutePath }
        if (combined.size <= 1000) files = combined
        else scope.launch { snackbar.showSnackbar(context.getString(R.string.transfer_limit)) }
    }
    val folderPicker = rememberStrataPicker { result ->
        result.paths.firstOrNull()?.let { run.choose(it) }
    }

    val offer = incoming
    Scaffold(
        modifier = Modifier.testTag("quick-transfer-screen"),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quick_transfer_title)) },
                actions = { TransferWindowButton() },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            QuickTransferCard(Icons.AutoMirrored.Rounded.Send, stringResource(R.string.quick_transfer_title), "quick-transfer-status") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        DeviceNameEditor(enabled = !active)
                        if (ip != null) {
                            Text(
                                stringResource(R.string.share_this_phone, ip!!),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily.Monospace,
                            )
                        } else {
                            Text(
                                stringResource(R.string.quick_transfer_no_wifi),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
                TransferStatus(status, offer != null, progress, onCancel = transfer::cancel)
            }

            QuickTransferCard(Icons.Rounded.Folder, stringResource(R.string.quick_transfer_receive_folder), "quick-transfer-folder") {
                SelectionContainer {
                    Text(
                        receiveDir,
                        style = MaterialTheme.typography.bodyMedium.asPath(),
                        fontFamily = FontFamily.Monospace,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    enabled = !active && receiveDir != run.defaultFolder,
                    onClick = { run.choose(run.defaultFolder) },
                ) { Text(stringResource(R.string.qt_reset)) }
                OutlinedButton(
                    onClick = { folderPicker.directory(initialPath = receiveDir) },
                    enabled = !active && offer == null,
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(R.string.quick_transfer_change_folder)) }
            }

            QuickTransferCard(Icons.Rounded.Devices, stringResource(R.string.quick_transfer_nearby), "quick-transfer-peers") {
                if (peers.isEmpty()) {
                    Text(
                        stringResource(R.string.quick_transfer_no_devices),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        peers.entries.sortedBy { it.value.lowercase(Locale.getDefault()) }.forEach { (host, label) ->
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f)) {
                                    Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(host, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(
                                    onClick = { transfer.send(host, files) },
                                    enabled = files.isNotEmpty() && !active,
                                    shapes = ButtonDefaults.shapes(),
                                ) { Text(stringResource(R.string.quick_transfer_send)) }
                            }
                        }
                    }
                    HorizontalDivider()
                }
                val ltr = MaterialTheme.typography.bodyMedium.copy(
                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                )
                OutlinedTextField(
                    value = manualIp,
                    onValueChange = {
                        manualIp = it.trim()
                        ipInvalid = false
                    },
                    label = { Text(stringResource(R.string.quick_transfer_manual_ip)) },
                    singleLine = true,
                    isError = ipInvalid,
                    supportingText = {
                        Text(
                            stringResource(
                                if (ipInvalid) R.string.quick_transfer_ip_invalid else R.string.quick_transfer_ip_hint,
                            ),
                        )
                    },
                    textStyle = ltr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        if (isSiteLocalIpv4(manualIp)) {
                            ipInvalid = false
                            transfer.send(manualIp.trim(), files)
                        } else {
                            ipInvalid = true
                        }
                    },
                    enabled = files.isNotEmpty() && !active,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.quick_transfer_send_to_ip)) }
            }

            QuickTransferCard(Icons.Rounded.FileDownload, stringResource(R.string.quick_transfer_files), "quick-transfer-files") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (files.isNotEmpty()) {
                        Text(
                            stringResource(R.string.quick_transfer_total, files.size, Formatters.size(files.sumOf { it.length() })),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Text(
                            stringResource(R.string.quick_transfer_no_files),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (files.isNotEmpty()) {
                        TextButton(onClick = { files = emptyList() }, enabled = !active) {
                            Text(stringResource(R.string.quick_transfer_clear))
                        }
                    }
                    TransferSources(
                        cache = run.cache,
                        enabled = !active,
                        currentFolder = currentFolder,
                        selection = files,
                        openInternal = { filePicker.openMultiple("*/*", currentFolder) },
                        add = { files = files + it },
                        report = { message -> scope.launch { snackbar.showSnackbar(context.getString(message)) } },
                    )
                }
                files.forEach { file ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                Formatters.size(file.length()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { files = files - file },
                            enabled = !active,
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.quick_transfer_remove, file.name),
                            )
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                QuickTransferCard(Icons.Rounded.Devices, stringResource(R.string.transfer_history), "quick-transfer-history") {
                    history.forEach { entry ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${if (entry.incoming) "↓" else "↑"} ${entry.host} · ${Formatters.size(entry.size)}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            entry.text?.let { message ->
                                TextButton(onClick = {
                                    context.getSystemService(ClipboardManager::class.java)
                                        ?.setPrimaryClip(ClipData.newPlainText(entry.name, message))
                                }) { Text(stringResource(R.string.common_copy)) }
                            }
                        }
                        entry.text?.let { message ->
                            SelectionContainer {
                                Text(
                                    message,
                                    modifier = Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                    TextButton(onClick = transfer::clearHistory) { Text(stringResource(R.string.common_clear)) }
                }
            }

            Text(
                stringResource(R.string.quick_transfer_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (offer != null) {
        ExpressiveDialog(
            onDismissRequest = { transfer.answer(false) },
            title = stringResource(R.string.quick_transfer_incoming_title),
            icon = Icons.Rounded.FileDownload,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.quick_transfer_incoming_from, offer.name, offer.host))
                    Text(stringResource(R.string.quick_transfer_total, offer.files.size, Formatters.size(offer.size)))
                    Text(
                        stringResource(R.string.quick_transfer_incoming_save, receiveDir),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider()
                    Column(Modifier.heightIn(max = 210.dp).verticalScroll(rememberScrollState())) {
                        offer.files.forEach { name ->
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { transfer.answer(true) },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(R.string.quick_transfer_accept)) }
            },
            dismissButton = {
                TextButton(onClick = { transfer.answer(false) }) {
                    Text(stringResource(R.string.quick_transfer_decline))
                }
            },
        )
    }
}

@Composable
private fun TransferStatus(status: String, receivingOffer: Boolean, progress: Float, onCancel: () -> Unit) {
    val label = when (status) {
        "idle" -> stringResource(R.string.quick_transfer_status_idle)
        "ready" -> stringResource(R.string.quick_transfer_status_ready)
        "waiting" -> stringResource(
            if (receivingOffer) R.string.quick_transfer_status_waiting_receive
            else R.string.quick_transfer_status_waiting_send,
        )
        "sending" -> stringResource(R.string.quick_transfer_status_sending)
        "receiving" -> stringResource(R.string.quick_transfer_status_receiving)
        "done" -> stringResource(R.string.quick_transfer_status_done)
        "cancelled" -> stringResource(R.string.quick_transfer_status_cancelled)
        "error" -> stringResource(R.string.quick_transfer_status_error)
        else -> status
    }
    val failed = status == "error"
    Text(
        label,
        style = MaterialTheme.typography.bodyMedium,
        color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
    )
    val active = status == "waiting" || status == "sending" || status == "receiving"
    if (active) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (status == "sending" || status == "receiving" || (status == "waiting" && !receivingOffer)) {
        OutlinedButton(
            onClick = onCancel,
            shapes = ButtonDefaults.shapes(),
        ) { Text(stringResource(R.string.quick_transfer_cancel)) }
    }
}

@Composable
private fun QuickTransferCard(
    icon: ImageVector,
    title: String,
    tag: String,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().testTag(tag),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}
