package dev.cluvex.strata.feature.picker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cluvex.strata.R
import dev.cluvex.strata.core.bookmarks.Bookmarks
import dev.cluvex.strata.core.data.sortFor
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.model.FolderSorts
import dev.cluvex.strata.core.remote.RemoteUri
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.feature.explorer.ExplorerViewModel
import dev.cluvex.strata.feature.explorer.Pane
import dev.cluvex.strata.feature.explorer.components.BookmarkActions
import dev.cluvex.strata.feature.explorer.components.BookmarksSheet
import dev.cluvex.strata.feature.explorer.components.SortSheet
import dev.cluvex.strata.feature.explorer.visibleItems
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerScreen(
    vm: ExplorerViewModel,
    mode: PickerMode,
    initialPath: String,
    suggestedName: String,
    onCancel: () -> Unit,
    onPicked: (List<String>) -> Unit,
) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val pane = ui.activePane
    val visible = remember(pane.path, pane.items, ui.settings) {
        visibleItems(pane, ui.settings, "")
    }
    val selectedFiles = remember(pane.items, pane.selected) {
        pane.items.filter { !it.isDirectory && it.path in pane.selected }
    }
    var menu by remember { mutableStateOf(false) }
    var sortOpen by remember { mutableStateOf(false) }
    var bookmarksOpen by remember { mutableStateOf(false) }
    var saveOpen by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    val start = remember(initialPath) {
        val f = File(initialPath)
        if (f.isDirectory) f.absolutePath else f.parent ?: initialPath
    }
    LaunchedEffect(start) {
        vm.setActive(Pane.LEFT)
        vm.openPath(Pane.LEFT, start)
    }
    LaunchedEffect(ui.message) {
        val message = ui.message ?: return@LaunchedEffect
        vm.consumeMessage()
        snackbar.showSnackbar(message)
    }
    LaunchedEffect(saveError) {
        val message = saveError ?: return@LaunchedEffect
        saveError = null
        snackbar.showSnackbar(message)
    }

    BackHandler {
        when {
            saveOpen -> saveOpen = false
            bookmarksOpen -> bookmarksOpen = false
            sortOpen -> sortOpen = false
            pane.history.canBack -> vm.goBack(Pane.LEFT)
            else -> onCancel()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = {
                        if (pane.history.canBack) vm.goBack(Pane.LEFT) else onCancel()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                title = {
                    Column {
                        Text(stringResource(mode.titleRes()), style = MaterialTheme.typography.labelMedium)
                        Text(
                            ui.displayPath(pane.path),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { bookmarksOpen = true }) {
                        Icon(Icons.Rounded.Bookmarks, contentDescription = stringResource(R.string.common_bookmarks))
                    }
                    Box {
                        IconButton(onClick = { menu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.common_more))
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.common_refresh)) },
                                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                                onClick = { menu = false; vm.refresh(Pane.LEFT) },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.common_sort)) },
                                leadingIcon = { Icon(Icons.Rounded.Sort, contentDescription = null) },
                                onClick = { menu = false; sortOpen = true },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.picker_exit)) },
                                onClick = { menu = false; onCancel() },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (mode != PickerMode.FILE) {
                Surface(tonalElevation = 3.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when (mode) {
                                PickerMode.FILES -> stringResource(R.string.picker_selected_count, selectedFiles.size)
                                PickerMode.DIRECTORY -> stringResource(R.string.picker_current_folder, pane.path)
                                PickerMode.SAVE -> stringResource(R.string.picker_current_folder, pane.path)
                                PickerMode.FILE -> ""
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            enabled = when (mode) {
                                PickerMode.FILES -> selectedFiles.isNotEmpty()
                                else -> true
                            },
                            onClick = {
                                when (mode) {
                                    PickerMode.FILES -> onPicked(selectedFiles.map { it.path })
                                    PickerMode.DIRECTORY -> onPicked(listOf(pane.path))
                                    PickerMode.SAVE -> saveOpen = true
                                    PickerMode.FILE -> Unit
                                }
                            },
                        ) {
                            Text(
                                when (mode) {
                                    PickerMode.FILES -> stringResource(R.string.common_select)
                                    PickerMode.DIRECTORY -> stringResource(R.string.picker_select_folder)
                                    PickerMode.SAVE -> stringResource(R.string.picker_save_here)
                                    PickerMode.FILE -> stringResource(R.string.common_select)
                                },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                pane.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                pane.error != null -> Text(
                    pane.error.orEmpty(),
                    Modifier.align(Alignment.Center).padding(24.dp),
                    color = MaterialTheme.colorScheme.error,
                )
                visible.isEmpty() -> Text(
                    stringResource(R.string.explorer_empty_folder),
                    Modifier.align(Alignment.Center).padding(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 8.dp)) {
                    items(visible, key = { it.path }) { item ->
                        PickerRow(
                            item = item,
                            mode = mode,
                            checked = item.path in pane.selected,
                            onOpen = {
                                if (item.isDirectory) {
                                    vm.openPath(Pane.LEFT, item.path)
                                } else {
                                    when (mode) {
                                        PickerMode.FILE -> onPicked(listOf(item.path))
                                        PickerMode.FILES -> vm.toggleSelect(Pane.LEFT, item, sound = false)
                                        PickerMode.SAVE, PickerMode.DIRECTORY -> Unit
                                    }
                                }
                            },
                        )
                    }
                }
            }
            if (pane.loading && visible.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }
        }
    }

    if (sortOpen) {
        val folder = pane.path
        val order = ui.settings.sortFor(folder)
        val own = ui.settings.folderSorts.containsKey(FolderSorts.key(folder))
        SortSheet(
            current = order,
            showHidden = ui.settings.showHidden,
            onChange = { next -> if (own) vm.setFolderSort(folder, next) else vm.setSort(next) },
            onToggleHidden = vm::setShowHidden,
            onDismiss = { sortOpen = false },
            thisFolderOnly = own,
            folderName = ui.displayPath(folder).substringAfterLast('/').ifBlank { ui.displayPath(folder) },
            onThisFolderOnly = { on -> vm.setFolderSort(folder, if (on) order else null) },
        )
    }

    if (bookmarksOpen) {
        BookmarksSheet(
            bookmarks = ui.bookmarks,
            actions = BookmarkActions(
                onOpen = { bookmark ->
                    bookmarksOpen = false
                    vm.openBookmark(Pane.LEFT, bookmark)
                },
                onAddCurrent = { vm.addBookmarks(listOf(pane.path)) },
                onUpdate = vm::updateBookmark,
                onMove = vm::moveBookmark,
                onDelete = vm::removeBookmark,
                onRenameGroup = vm::renameBookmarkGroup,
                onDeleteGroup = vm::deleteBookmarkGroup,
            ),
            onDismiss = { bookmarksOpen = false },
        )
    }

    if (saveOpen) {
        SaveFileDialog(
            folder = pane.path,
            initialName = suggestedName,
            onSave = { name ->
                val folder = pane.path
                if (RemoteUri.isRemote(folder)) {
                    saveError = context.getString(R.string.picker_cannot_write, folder)
                    return@SaveFileDialog
                }
                val file = File(folder, name)
                val failure = runCatching {
                    require(!file.isDirectory) { context.getString(R.string.picker_cannot_write, file.path) }
                    if (!file.exists()) require(file.createNewFile()) { context.getString(R.string.picker_cannot_write, file.path) }
                }.exceptionOrNull()
                if (failure != null) {
                    saveError = failure.message ?: context.getString(R.string.picker_cannot_write, file.path)
                } else {
                    saveOpen = false
                    onPicked(listOf(file.absolutePath))
                }
            },
            onDismiss = { saveOpen = false },
        )
    }
}

private fun PickerMode.titleRes(): Int = when (this) {
    PickerMode.FILE -> R.string.picker_open_file
    PickerMode.FILES -> R.string.picker_open_files
    PickerMode.DIRECTORY -> R.string.picker_select_folder_title
    PickerMode.SAVE -> R.string.picker_save_file
}

@Composable
private fun PickerRow(
    item: FileItem,
    mode: PickerMode,
    checked: Boolean,
    onOpen: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Text(
                if (item.isDirectory) stringResource(R.string.common_folder) else Formatters.size(item.size),
                style = MaterialTheme.typography.bodySmall,
            )
        },
        leadingContent = {
            Icon(
                if (item.isDirectory) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                contentDescription = null,
                tint = if (item.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            when {
                mode == PickerMode.FILES && !item.isDirectory -> Checkbox(checked = checked, onCheckedChange = null)
                item.isDirectory -> Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                else -> Unit
            }
        },
        modifier = Modifier.clickable(onClick = onOpen),
    )
}

@Composable
private fun SaveFileDialog(
    folder: String,
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var overwrite by remember(initialName) { mutableStateOf(false) }
    var error by remember(initialName) { mutableStateOf<String?>(null) }
    val trimmed = name.trim()
    val invalid = trimmed.isEmpty() || trimmed == "." || trimmed == ".." || '/' in trimmed || '\\' in trimmed
    val target = if (invalid) null else File(folder, trimmed)
    val invalidName = stringResource(R.string.common_invalid_name)

    if (overwrite && target != null) {
        AlertDialog(
            onDismissRequest = { overwrite = false },
            title = { Text(stringResource(R.string.picker_overwrite_title)) },
            text = { Text(stringResource(R.string.picker_overwrite_message, target.name)) },
            confirmButton = {
                TextButton(onClick = { onSave(trimmed) }) { Text(stringResource(R.string.common_replace)) }
            },
            dismissButton = {
                TextButton(onClick = { overwrite = false }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.picker_save_file)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(folder, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text(stringResource(R.string.picker_file_name)) },
                    singleLine = true,
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        invalid || target == null -> error = invalidName
                        target.exists() -> overwrite = true
                        else -> onSave(trimmed)
                    }
                },
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}
