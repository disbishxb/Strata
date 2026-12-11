package dev.cluvex.strata.feature.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.BuildConfig
import dev.cluvex.strata.R
import dev.cluvex.strata.core.update.UpdateInstaller
import dev.cluvex.strata.core.update.UpdateRelease
import dev.cluvex.strata.core.data.StrataSettings
import dev.cluvex.strata.core.update.UpdateRepository
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.feature.settings.SettingsActions
import dev.cluvex.strata.feature.settings.SettingsGroup
import dev.cluvex.strata.feature.settings.SettingsPageScaffold
import dev.cluvex.strata.feature.settings.switch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun UpdatePage(
    onBack: () -> Unit,
    act: SettingsActions,
    settings: StrataSettings,
    vm: UpdateViewModel = viewModel(),
) {
    val context = LocalContext.current
    val ui by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { if (settings.updateAutoCheck) vm.check() }
    LaunchedEffect(ui.installFile) {
        val file = ui.installFile ?: return@LaunchedEffect
        if (UpdateInstaller.install(context, file)) vm.consumeInstall() else vm.installFailed()
    }
    LaunchedEffect(ui.release?.tag, settings.updateAutoDownload) {
        val release = ui.release ?: return@LaunchedEffect
        if (settings.updateAutoDownload && vm.claimAutoDownload(release.tag)) vm.download()
    }

    SettingsPageScaffold(
        title = stringResource(R.string.settings_page_update),
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::check, enabled = !ui.checking && !ui.downloading) {
                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.update_check))
            }
        },
    ) {
        VersionHero()
        Spacer(Modifier.height(16.dp))
        when {
            ui.checking -> CheckingCard()
            ui.checkError != null -> ErrorCard(ui.checkError.orEmpty(), vm::check) { openReleases(context) }
            ui.noRelease -> EmptyCard(stringResource(R.string.update_no_releases), stringResource(R.string.update_open_releases)) { openReleases(context) }
            ui.upToDate -> LatestCard(vm::check)
            ui.release != null -> ReleaseCard(
                release = ui.release!!,
                downloading = ui.downloading,
                progress = ui.progress,
                downloadError = ui.downloadError,
                onDownload = vm::download,
                onOpenReleases = { openReleases(context) },
            )
            else -> EmptyCard(stringResource(R.string.update_check), stringResource(R.string.update_check)) { vm.check() }
        }
        val prefsTitle = stringResource(R.string.update_prefs)
        val checkTitle = stringResource(R.string.update_auto_check_title)
        val checkSummary = stringResource(R.string.update_auto_check_summary)
        val downloadTitle = stringResource(R.string.update_auto_download_title)
        val downloadSummary = stringResource(R.string.update_auto_download_summary)
        SettingsGroup(title = prefsTitle) {
            switch(
                title = checkTitle,
                checked = settings.updateAutoCheck,
                onChange = { act.run { setUpdateAutoCheck(it) } },
                summary = checkSummary,
                icon = Icons.Rounded.Refresh,
            )
            switch(
                title = downloadTitle,
                checked = settings.updateAutoDownload,
                onChange = { act.run { setUpdateAutoDownload(it) } },
                summary = downloadSummary,
                icon = Icons.Rounded.CloudDownload,
            )
        }
        Text(
            stringResource(R.string.update_footer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 18.dp, start = 4.dp, end = 4.dp),
        )
    }
}

@Composable
private fun VersionHero() {
    val colors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.surfaceContainerHigh,
    )
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(58.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.update_current_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CheckingCard() {
    StatusCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LoadingIndicator(Modifier.size(34.dp))
            Column {
                Text(stringResource(R.string.update_checking), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.update_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LatestCard(check: () -> Unit) {
    StatusCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.update_latest), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.update_footer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
        }
        FilledTonalButton(onClick = check, shapes = ButtonDefaults.shapes()) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.update_check))
        }
    }
}

@Composable
private fun EmptyCard(message: String, actionLabel: String, action: () -> Unit) {
    StatusCard {
        Text(message, style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = action, shapes = ButtonDefaults.shapes()) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun ErrorCard(message: String, retry: () -> Unit, openReleases: () -> Unit) {
    StatusCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(34.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.update_check_failed), style = MaterialTheme.typography.titleMedium)
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = retry, shapes = ButtonDefaults.shapes()) { Text(stringResource(R.string.update_retry)) }
            OutlinedButton(onClick = openReleases, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.update_open_releases))
            }
        }
    }
}

@Composable
private fun ReleaseCard(
    release: UpdateRelease,
    downloading: Boolean,
    progress: Float,
    downloadError: String?,
    onDownload: () -> Unit,
    onOpenReleases: () -> Unit,
) {
    val asset = remember(release) { UpdateRepository.pickAsset(release, Build.SUPPORTED_ABIS.toList()) }
    val abi = remember(asset) {
        listOf("arm64-v8a", "armeabi-v7a", "x86_64", "universal").firstOrNull { asset?.name?.contains(it, ignoreCase = true) == true }
    }
    StatusCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.update_available, release.tag), style = MaterialTheme.typography.titleMedium)
                if (release.title.isNotBlank() && release.title != release.tag) {
                    Text(release.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (release.publishedAt.isNotBlank()) {
                    Text(
                        stringResource(R.string.update_published, release.publishedAt.take(10)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (abi != null) {
                AssistChip(onClick = {}, label = { Text(stringResource(R.string.update_abi, abi)) })
            }
            if (asset != null && asset.size > 0) {
                AssistChip(onClick = {}, label = { Text(Formatters.size(asset.size)) })
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 2.dp))
        Text(stringResource(R.string.update_notes), style = MaterialTheme.typography.labelLarge)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SelectionContainer {
                Column(
                    Modifier
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                ) {
                    Text(
                        release.notes.ifBlank { stringResource(R.string.update_notes) },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        if (downloadError != null) {
            Text(stringResource(R.string.update_download_failed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Text(downloadError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (downloading) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Text(
                stringResource(R.string.update_downloading, (progress * 100).roundToInt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onDownload, shapes = ButtonDefaults.shapes(), enabled = asset != null) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.update_download))
                }
                OutlinedButton(onClick = onOpenReleases, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.update_open_releases))
                }
            }
        }
    }
}

@Composable
private fun StatusCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

private fun openReleases(context: Context) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(UpdateRepository.releasesUrl)))
    }
}
