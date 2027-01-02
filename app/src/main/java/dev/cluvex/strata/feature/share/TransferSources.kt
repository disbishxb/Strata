package dev.cluvex.strata.feature.share

import android.content.ClipboardManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.OpenableColumns
import android.system.Os
import android.system.OsConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.R
import dev.cluvex.strata.feature.picker.rememberStrataPicker
import dev.cluvex.strata.ui.expressive.ExpressiveDialog
import kotlinx.coroutines.*
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private data class AppSource(val label: String, val info: ApplicationInfo)

private suspend fun InputStream.transferInto(out: OutputStream) {
    val buffer = ByteArray(65536)
    while (true) {
        currentCoroutineContext().ensureActive()
        val n = read(buffer)
        if (n < 0) break
        out.write(buffer, 0, n)
    }
}

private fun File.destination(name: String): File {
    val clean = name.map {
        if (it.isISOControl() || it.category == CharCategory.FORMAT || it in "/\\") '_' else it
    }.joinToString("").trim().trim('.').ifEmpty { "file" }
    val dir = resolve(UUID.randomUUID().toString())
    check(dir.mkdirs())
    return dir.resolve(clean)
}

private suspend fun File.document(context: Context, uri: Uri): File {
    require(uri.scheme == "content")
    val resolver = context.contentResolver
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null }
    val target = destination(name ?: "file")
    checkNotNull(resolver.openInputStream(uri)).use { input ->
        target.outputStream().use { input.transferInto(it) }
    }
    return target
}

private suspend fun File.application(source: AppSource): File {
    val info = source.info
    val base = File(info.sourceDir)
    val splits = info.splitSourceDirs.orEmpty()
    val name = info.packageName
    if (splits.isEmpty()) {
        val target = destination("$name.apk")
        base.inputStream().use { input -> target.outputStream().use { input.transferInto(it) } }
        return target
    }
    val target = destination("$name.apks")
    ZipOutputStream(target.outputStream().buffered()).use { zip ->
        zip.setLevel(0)
        for (apk in listOf(base) + splits.map(::File)) {
            zip.putNextEntry(ZipEntry(apk.name))
            apk.inputStream().use { it.transferInto(zip) }
            zip.closeEntry()
        }
    }
    return target
}

private suspend fun File.archive(folder: File): File {
    val root = folder.canonicalFile
    require(root.isDirectory && !canonicalFile.toPathCompat().startsWith(root.toPathCompat()))
    val target = destination("${root.name}.zip")
    ZipOutputStream(target.outputStream().buffered()).use { zip ->
        zip.setLevel(1)
        for (file in root.walkTopDown().onEnter {
            !OsConstants.S_ISLNK(Os.lstat(it.path).st_mode)
        }.onFail { _, error -> throw error }) {
            currentCoroutineContext().ensureActive()
            val mode = Os.lstat(file.path).st_mode
            if (!OsConstants.S_ISREG(mode) && !OsConstants.S_ISDIR(mode)) continue
            val path = file.relativeTo(root).path
            if (path.isEmpty()) continue
            if (file.isDirectory) {
                zip.putNextEntry(ZipEntry("$path/"))
            } else {
                zip.putNextEntry(ZipEntry(path))
                file.inputStream().use { it.transferInto(zip) }
            }
            zip.closeEntry()
        }
    }
    return target
}

private fun File.toPathCompat() = path.trimEnd('/') + "/"

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TransferSources(
    cache: File,
    enabled: Boolean,
    currentFolder: String?,
    selection: List<File>,
    openInternal: () -> Unit,
    add: (List<File>) -> Unit,
    report: (Int) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(selection)
    val append by rememberUpdatedState(add)
    var expanded by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf<String?>(null) }
    var preparing by remember { mutableStateOf<Job?>(null) }
    DisposableEffect(cache) {
        onDispose {
            preparing?.cancel()
        }
    }
    DisposableEffect(selection) {
        onDispose {
            val removed = selection - latest.toSet()
            scope.launch(Dispatchers.IO) {
                removed.filter { it.parentFile?.parentFile?.parentFile == cache }.forEach { it.parentFile?.deleteRecursively() }
            }
        }
    }
    fun prepare(block: suspend File.() -> List<File>) {
        if (preparing != null) return
        preparing = scope.launch {
            val batch = cache.resolve(UUID.randomUUID().toString())
            var keep = false
            try {
                val result = withContext(Dispatchers.IO) { batch.block() }
                if (latest.size + result.size > 1000) report(R.string.transfer_limit)
                else {
                    append(result)
                    keep = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                report(R.string.transfer_failed)
            } finally {
                if (!keep) withContext(NonCancellable + Dispatchers.IO) { batch.deleteRecursively() }
                preparing = null
            }
        }
    }
    val documents = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) prepare { uris.distinct().map { document(context, it) } }
    }
    val folders = rememberStrataPicker { result ->
        result.paths.firstOrNull()?.let { path -> prepare { listOf(archive(File(path))) } }
    }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = enabled && preparing == null,
            shapes = ButtonDefaults.shapes(),
        ) {
            Text(stringResource(R.string.quick_transfer_pick_files))
            Icon(Icons.Rounded.ArrowDropDown, null)
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            @Composable
            fun option(label: Int, action: () -> Unit) {
                DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = {
                    expanded = false
                    runCatching { action() }.onFailure { report(R.string.transfer_failed) }
                })
            }
            option(R.string.transfer_internal, openInternal)
            option(R.string.transfer_system) { documents.launch(arrayOf("*/*")) }
            option(R.string.transfer_folder) { folders.directory(initialPath = currentFolder) }
            HorizontalDivider()
            option(R.string.transfer_media) { documents.launch(arrayOf("image/*", "video/*")) }
            option(R.string.transfer_audio) { documents.launch(arrayOf("audio/*")) }
            option(R.string.transfer_apps) { apps = true }
            HorizontalDivider()
            option(R.string.transfer_text) { draft = "" }
            option(R.string.transfer_clip) {
                val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
                val item = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)
                val text = item?.text?.toString()
                val uri = item?.uri
                when {
                    !text.isNullOrBlank() -> draft = text
                    uri?.scheme == "content" -> prepare { listOf(document(context, uri)) }
                    uri != null -> draft = uri.toString()
                    else -> report(R.string.transfer_empty)
                }
            }
        }
    }
    preparing?.let { job ->
        ExpressiveDialog(
            onDismissRequest = { job.cancel() },
            title = stringResource(R.string.transfer_preparing),
            text = { LinearProgressIndicator(Modifier.fillMaxWidth()) },
            confirmButton = { TextButton(onClick = { job.cancel() }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
    if (apps) AppSelection({ apps = false }) { chosen ->
        apps = false
        prepare { chosen.map { application(it) } }
    }
    draft?.let { value ->
        ExpressiveDialog(
            onDismissRequest = { draft = null },
            title = stringResource(R.string.transfer_text),
            text = {
                OutlinedTextField(value, { draft = it }, Modifier.fillMaxWidth(), minLines = 3, maxLines = 8)
            },
            confirmButton = {
                Button(enabled = value.isNotBlank(), onClick = {
                    draft = null
                    prepare {
                        listOf(destination("Text-${System.currentTimeMillis()}.txt").apply { writeText(value) })
                    }
                }) { Text(stringResource(R.string.common_add)) }
            },
            dismissButton = { TextButton(onClick = { draft = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun AppSelection(close: () -> Unit, submit: (List<AppSource>) -> Unit) {
    val pm = LocalContext.current.packageManager
    val installed by produceState<List<AppSource>?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                pm.getInstalledApplications(0).map { AppSource(it.loadLabel(pm).toString(), it) }
                    .sortedWith(compareBy({ it.info.flags and ApplicationInfo.FLAG_SYSTEM }, { it.label.lowercase() }))
            }.getOrDefault(emptyList())
        }
    }
    var query by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<AppSource>() }
    ExpressiveDialog(
        onDismissRequest = close,
        title = stringResource(R.string.transfer_apps),
        text = {
            Column {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.common_search)) })
                val list = installed
                if (list == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                else {
                    val matches = remember(list, query) {
                        list.filter { it.label.contains(query, true) || it.info.packageName.contains(query, true) }
                    }
                    if (matches.isEmpty()) Text(stringResource(R.string.transfer_no_apps))
                    LazyColumn(Modifier.heightIn(max = 320.dp)) {
                        items(matches, key = { it.info.packageName }) { item ->
                            val checked = item in selected
                            Row(Modifier.fillMaxWidth().toggleable(checked) {
                                if (it) selected.add(item) else selected.remove(item)
                            }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked, null)
                                Column(Modifier.padding(start = 12.dp)) {
                                    Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.info.packageName, style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = selected.isNotEmpty(), onClick = { submit(selected.toList()) }) {
                Text("${stringResource(R.string.common_add)} (${selected.size})")
            }
        },
        dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.common_cancel)) } },
    )
}
