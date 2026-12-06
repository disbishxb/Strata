package dev.cluvex.strata.feature.plugin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.R
import dev.cluvex.strata.core.plugin.InstalledPlugin
import dev.cluvex.strata.core.plugin.PluginError
import dev.cluvex.strata.core.plugin.PluginException
import dev.cluvex.strata.core.plugin.PluginStore
import dev.cluvex.strata.feature.picker.rememberStrataPicker
import dev.cluvex.strata.ui.expressive.ExpressiveEmptyState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var plugins by remember { mutableStateOf<List<InstalledPlugin>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var detail by remember { mutableStateOf<InstalledPlugin?>(null) }
    var uninstall by remember { mutableStateOf<InstalledPlugin?>(null) }
    var replace by remember { mutableStateOf<File?>(null) }

    fun refresh() {
        scope.launch {
            plugins = withContext(Dispatchers.IO) { PluginStore.list(context) }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }

    fun install(file: File, overwrite: Boolean) {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { PluginStore.install(context, file, overwrite) }
            }
            result.onSuccess { plugin ->
                refresh()
                snackbar.showSnackbar(context.getString(R.string.plugin_strp_installed, plugin.manifest.name))
            }.onFailure { failure ->
                val error = (failure as? PluginException)?.error
                if (error == PluginError.EXISTS) {
                    replace = file
                } else {
                    snackbar.showSnackbar(context.getString(R.string.plugin_install_error, context.getString(errorRes(error))))
                }
            }
        }
    }

    val picker = rememberStrataPicker { result ->
        result.paths.firstOrNull()?.let { install(File(it), false) }
    }

    Scaffold(
        modifier = Modifier.testTag("plugins-screen"),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.plugin_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = { picker.open("*/*") }, modifier = Modifier.testTag("plugin-install")) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.plugin_install))
                    }
                },
            )
        },
    ) { padding ->
        when {
            loading -> CircularProgressIndicator(Modifier.fillMaxSize().padding(padding), strokeWidth = 2.dp)
            plugins.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ExpressiveEmptyState(
                    title = stringResource(R.string.plugin_empty_title),
                    body = stringResource(R.string.plugin_empty_body),
                    icon = Icons.Rounded.Extension,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(onClick = { picker.open("*/*") }, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.plugin_install))
                }
            }
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            ) {
                items(plugins, key = { it.id }) { plugin ->
                    PluginCard(
                        plugin = plugin,
                        onDetails = { detail = plugin },
                        onToggle = { enabled ->
                            scope.launch {
                                withContext(Dispatchers.IO) { PluginStore.setEnabled(context, plugin.id, enabled) }
                                refresh()
                            }
                        },
                        onUninstall = { uninstall = plugin },
                    )
                }
            }
        }
    }

    detail?.let { plugin ->
        PluginDetails(plugin = plugin, onDismiss = { detail = null })
    }

    uninstall?.let { plugin ->
        AlertDialog(
            onDismissRequest = { uninstall = null },
            title = { Text(stringResource(R.string.plugin_uninstall_title, plugin.manifest.name)) },
            text = { Text(stringResource(R.string.plugin_uninstall_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) { PluginStore.uninstall(context, plugin.id) }
                            uninstall = null
                            refresh()
                        }
                    },
                ) { Text(stringResource(R.string.plugin_uninstall), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { uninstall = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }

    replace?.let { file ->
        AlertDialog(
            onDismissRequest = { replace = null },
            title = { Text(stringResource(R.string.plugin_package_replace_title)) },
            text = { Text(stringResource(R.string.plugin_replace_message, file.name)) },
            confirmButton = {
                TextButton(onClick = { replace = null; install(file, true) }) {
                    Text(stringResource(R.string.plugin_replace_action))
                }
            },
            dismissButton = { TextButton(onClick = { replace = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun PluginCard(
    plugin: InstalledPlugin,
    onDetails: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onUninstall: () -> Unit,
) {
    Card(Modifier.fillMaxWidth().testTag("plugin-card-${plugin.id}")) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Extension,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(plugin.manifest.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        stringResource(R.string.plugin_version_author, plugin.manifest.version, plugin.manifest.author ?: plugin.id),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(if (plugin.isOfficial) R.string.plugin_official else R.string.plugin_third_party),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (plugin.isOfficial) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    )
                }
                Switch(checked = plugin.enabled, onCheckedChange = onToggle, modifier = Modifier.testTag("plugin-switch"))
            }
            plugin.manifest.description?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                plugin.capabilities.forEach { capability ->
                    AssistChip(onClick = onDetails, label = { Text(stringResource(capabilityLabel(capability))) })
                }
            }
            Text(
                stringResource(R.string.plugin_credential, plugin.credential),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDetails) { Text(stringResource(R.string.plugin_details)) }
                TextButton(onClick = onUninstall) { Text(stringResource(R.string.plugin_uninstall), color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun PluginDetails(plugin: InstalledPlugin, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(plugin.manifest.name) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(R.string.plugin_strp_id, plugin.manifest.id), fontFamily = FontFamily.Monospace)
                Text(stringResource(R.string.plugin_strp_version, plugin.manifest.version))
                plugin.manifest.author?.let { Text(stringResource(R.string.plugin_author, it)) }
                val capabilityText = plugin.capabilities.map { stringResource(capabilityLabel(it)) }.joinToString()
                Text(stringResource(R.string.plugin_capabilities, capabilityText))
                Text(
                    stringResource(R.string.plugin_restart_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(if (plugin.isOfficial) R.string.plugin_official else R.string.plugin_third_party),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (plugin.isOfficial) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                )
                Text(stringResource(R.string.plugin_credential_full), style = MaterialTheme.typography.labelMedium)
                SelectionContainer {
                    Text(plugin.credential, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
                if (!plugin.isOfficial) {
                    Text(
                        stringResource(R.string.plugin_third_party_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (plugin.grammars.isNotEmpty()) {
                    Text(stringResource(R.string.plugin_bundled_grammars, plugin.grammars.joinToString { it.name }))
                }
                val opens = plugin.actions.open.keys
                if (opens.isNotEmpty()) {
                    Text(stringResource(R.string.plugin_open_extensions, opens.joinToString()))
                }
                plugin.manifest.description?.let { Text(it) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } },
    )
}

private fun capabilityLabel(capability: String): Int = when (capability) {
    "text" -> R.string.plugin_cap_text
    "ui" -> R.string.plugin_cap_ui
    "backend" -> R.string.plugin_cap_backend
    "grammar" -> R.string.plugin_cap_grammar
    else -> R.string.plugin_cap_other
}

private fun errorRes(error: PluginError?): Int = when (error) {
    PluginError.INVALID_ARCHIVE -> R.string.plugin_error_archive
    PluginError.MISSING_MANIFEST -> R.string.plugin_error_manifest
    PluginError.INVALID_MANIFEST -> R.string.plugin_error_invalid
    PluginError.EXISTS -> R.string.plugin_error_exists
    PluginError.UNSAFE_PATH -> R.string.plugin_error_unsafe
    PluginError.TOO_LARGE -> R.string.plugin_error_large
    PluginError.CREDENTIAL_IN_USE -> R.string.plugin_error_credential
    PluginError.IO, null -> R.string.plugin_error_io
}
