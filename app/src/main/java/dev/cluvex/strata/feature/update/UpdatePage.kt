package dev.cluvex.strata.feature.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.BuildConfig
import dev.cluvex.strata.R
import dev.cluvex.strata.core.update.UpdateInstaller
import dev.cluvex.strata.core.update.UpdateRepository
import dev.cluvex.strata.feature.settings.SettingsPageScaffold
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdatePage(
    onBack: () -> Unit,
    vm: UpdateViewModel = viewModel(),
) {
    val context = LocalContext.current
    val ui by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { vm.check() }
    LaunchedEffect(ui.installFile) {
        val file = ui.installFile ?: return@LaunchedEffect
        if (UpdateInstaller.install(context, file)) vm.consumeInstall() else vm.installFailed()
    }

    SettingsPageScaffold(stringResource(R.string.settings_page_update), onBack) {
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.update_current_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Card(Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    ui.checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                        LoadingIndicator(Modifier.size(28.dp))
                        Text(
                            stringResource(R.string.update_checking),
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }

                    ui.checkError != null -> {
                        Text(stringResource(R.string.update_check_failed), style = MaterialTheme.typography.titleMedium)
                        Text(
                            ui.checkError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = vm::check) { Text(stringResource(R.string.update_retry)) }
                            OutlinedButton(onClick = { openReleases(context) }) { Text(stringResource(R.string.update_open_releases)) }
                        }
                    }

                    ui.noRelease -> {
                        Text(stringResource(R.string.update_no_releases), style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { openReleases(context) }) { Text(stringResource(R.string.update_open_releases)) }
                    }

                    ui.upToDate -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            stringResource(R.string.update_latest),
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }

                    ui.release != null -> {
                        val release = ui.release!!
                        Text(
                            stringResource(R.string.update_available, release.tag),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (release.publishedAt.isNotBlank()) {
                            Text(
                                stringResource(R.string.update_published, release.publishedAt.take(10)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (release.notes.isNotBlank()) {
                            Text(stringResource(R.string.update_notes), style = MaterialTheme.typography.labelLarge)
                            Text(release.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                        ui.downloadError?.let { message ->
                            Text(
                                stringResource(R.string.update_download_failed),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (ui.downloading) {
                            LinearProgressIndicator(progress = { ui.progress }, modifier = Modifier.fillMaxWidth())
                            Text(
                                stringResource(R.string.update_downloading, (ui.progress * 100).roundToInt()),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = vm::download) { Text(stringResource(R.string.update_download)) }
                                OutlinedButton(onClick = { openReleases(context) }) {
                                    Text(stringResource(R.string.update_open_releases))
                                }
                            }
                        }
                    }

                    else -> Button(onClick = vm::check) { Text(stringResource(R.string.update_check)) }
                }
            }
        }
    }
}

private fun openReleases(context: Context) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(UpdateRepository.releasesUrl)))
    }
}
