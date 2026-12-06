package dev.cluvex.strata.feature.plugin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.R
import dev.cluvex.strata.core.plugin.PluginError
import dev.cluvex.strata.core.plugin.PluginException
import dev.cluvex.strata.core.plugin.PluginPreview
import dev.cluvex.strata.core.plugin.PluginStore
import dev.cluvex.strata.ui.rememberSheetState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginPackageSheet(
    path: String,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
    onManage: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var preview by remember(path) { mutableStateOf<PluginPreview?>(null) }
    var busy by remember(path) { mutableStateOf(false) }
    var error by remember(path) { mutableStateOf<Int?>(null) }
    val sheetState = rememberSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(path) {
        preview = withContext(Dispatchers.IO) {
            PluginStore.preview(context, File(path))
        }
    }

    LaunchedEffect(preview) {
        if (preview != null) {
            withFrameNanos { }
            sheetState.show()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.plugin_package_title), style = MaterialTheme.typography.headlineSmall)
            Text(File(path).name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val current = preview
            if (current == null) {
                CircularProgressIndicator(Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.plugin_package_reading))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
                return@Column
            }
            when (current) {
                is PluginPreview.Invalid -> {
                    Text(
                        stringResource(R.string.plugin_package_invalid, stringResource(errorRes(current.error))),
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) }
                }
                is PluginPreview.Ready -> {
                    val manifest = current.manifest
                    Text(manifest.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.plugin_version_author, manifest.version, manifest.author ?: manifest.id),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(if (manifest.isOfficial) R.string.plugin_official else R.string.plugin_third_party),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (manifest.isOfficial) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        stringResource(R.string.plugin_credential, manifest.credential),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    manifest.description?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    current.installed?.let {
                        Text(stringResource(R.string.plugin_package_installed_version, it.manifest.version))
                    }
                    if (!manifest.isOfficial) {
                        Text(
                            stringResource(R.string.plugin_third_party_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val credentialTaken = current.credentialOwner != null
                    if (credentialTaken) {
                        Text(
                            stringResource(R.string.plugin_package_clash, current.credentialOwner?.manifest?.name.orEmpty()),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                    HorizontalDivider()
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            error = null
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    runCatching {
                                        PluginStore.install(context, File(path), replace = current.installed != null)
                                    }
                                }
                                busy = false
                                result.onSuccess { plugin ->
                                    onMessage(context.getString(R.string.plugin_strp_installed, plugin.manifest.name))
                                    onDismiss()
                                }.onFailure { failure ->
                                    error = errorRes((failure as? PluginException)?.error)
                                }
                            }
                        },
                        enabled = !busy && !credentialTaken,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                if (current.installed != null) R.string.plugin_package_replace else R.string.plugin_package_install,
                            ),
                        )
                    }
                    TextButton(onClick = { onDismiss(); onManage() }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.plugin_package_manage))
                    }
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.common_cancel))
                    }
                }
            }
        }
    }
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
