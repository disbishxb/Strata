package dev.cluvex.strata.feature.media

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.cluvex.strata.R
import dev.cluvex.strata.core.media.FontInfo
import dev.cluvex.strata.core.media.FontInfoReader
import dev.cluvex.strata.core.media.FontLibrary
import dev.cluvex.strata.core.media.MediaFiles
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.feature.picker.rememberStrataPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FontsScreen(
    activeFont: String,
    onActiveFont: (String) -> Unit,
    onBack: () -> Unit,
    onOpen: (FileItem) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val fonts = remember { mutableStateListOf<File>() }
    val infos = remember { mutableStateMapOf<String, FontInfo>() }
    var pendingDelete by remember { mutableStateOf<File?>(null) }
    var revision by remember { mutableStateOf(0) }

    LaunchedEffect(revision) {
        fonts.clear()
        infos.clear()
        val loaded = withContext(Dispatchers.IO) { FontLibrary.list(context) }
        fonts.addAll(loaded)
        withContext(Dispatchers.IO) {
            for (file in loaded) {
                runCatching { FontInfoReader.read(file) }.getOrNull()?.let { infos[file.path] = it }
            }
        }
    }
    BackHandler(onBack = onBack)
    val picker = rememberStrataPicker { result ->
        val path = result.paths.firstOrNull() ?: return@rememberStrataPicker
        scope.launch {
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    val original = File(path)
                    val readable = MediaFiles.readable(original, FileItem.of(original).access, File(context.cacheDir, "font_import"))
                    FontLibrary.import(context, readable)
                }
            }
            outcome.onSuccess {
                revision++
                snackbar.showSnackbar(context.getString(R.string.fonts_imported, it.name))
            }.onFailure {
                snackbar.showSnackbar(context.getString(R.string.fonts_import_failed))
            }
        }
    }

    Scaffold(
        modifier = Modifier.testTag("fonts-screen"),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                title = { Text(stringResource(R.string.fonts_title)) },
                actions = {
                    IconButton(onClick = { picker.open("font/*", context.filesDir.path) }) {
                        Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.fonts_import))
                    }
                },
            )
        },
    ) { padding ->
        if (fonts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.FontDownload, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.fonts_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().clickable { onActiveFont("") }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RadioButton(selected = activeFont.isEmpty(), onClick = { onActiveFont("") })
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.fonts_system_default), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    stringResource(R.string.media_font_sample),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                items(fonts, key = { it.path }) { file ->
                    val family = remember(file.path) { FontFamily(Font(file)) }
                    val info = infos[file.path]
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpen(FileItem.of(file)) }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(info?.fullName ?: info?.family ?: file.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${file.name} · ${Formatters.size(file.length())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    stringResource(R.string.media_font_sample),
                                    fontFamily = family,
                                    fontSize = 18.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            RadioButton(
                                selected = activeFont == file.name,
                                onClick = {
                                    onActiveFont(if (activeFont == file.name) "" else file.name)
                                },
                            )
                            IconButton(onClick = { pendingDelete = file }) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.fonts_delete))
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.fonts_delete)) },
            text = { Text(stringResource(R.string.fonts_delete_confirm, file.name)) },
            confirmButton = {
                TextButton(onClick = {
                    val wasActive = activeFont == file.name
                    val removed = FontLibrary.remove(context, file)
                    pendingDelete = null
                    if (removed) {
                        if (wasActive) onActiveFont("")
                        revision++
                        scope.launch { snackbar.showSnackbar(context.getString(R.string.fonts_deleted)) }
                    }
                }) { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}
