package dev.cluvex.strata.feature.media

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import android.graphics.BitmapFactory
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.media.AudioTags
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.feature.picker.rememberStrataPicker
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AudioTagsScreen(
    item: FileItem,
    rootEnabled: Boolean,
    onBack: () -> Unit,
    vm: AudioTagsViewModel = viewModel(),
) {
    LaunchedEffect(item.path) { vm.load(item, rootEnabled) }
    val ui by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var draft by remember(ui.data) { mutableStateOf(ui.data) }
    var artworkBytes by remember(ui.data) { mutableStateOf(ui.data?.artwork) }
    var artworkMime by remember(ui.data) { mutableStateOf(ui.data?.artworkMime) }
    var confirmLeave by remember { mutableStateOf(false) }
    val dirty = draft != null && (draft != ui.data || !(artworkBytes contentEquals ui.data?.artwork))
    val pickCover = rememberStrataPicker { result ->
        val path = result.paths.firstOrNull() ?: return@rememberStrataPicker
        runCatching {
            val bytes = File(path).readBytes()
            if (bytes.size <= 8 * 1024 * 1024) {
                artworkBytes = bytes
                artworkMime = AudioTags.sniffMime(bytes)
            }
        }
    }
    LaunchedEffect(ui.message) {
        ui.message?.let { snackbar.showSnackbar(it); vm.consumeMessage() }
    }
    LaunchedEffect(ui.error) {
        ui.error?.let { snackbar.showSnackbar(it) }
    }

    fun leave() {
        if (dirty && !ui.readOnly) confirmLeave = true else onBack()
    }
    BackHandler { leave() }

    Scaffold(
        modifier = Modifier.testTag("audio-tags"),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = ::leave) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                title = {
                    Column {
                        Text(stringResource(R.string.audio_tags_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                },
                actions = {
                    if (!ui.readOnly && draft != null) {
                        IconButton(
                            onClick = {
                                val current = draft ?: return@IconButton
                                vm.save(current.copy(artwork = artworkBytes, artworkMime = artworkMime))
                            },
                            enabled = dirty && !ui.saving,
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = stringResource(R.string.common_save))
                        }
                    }
                },
            )
        },
    ) { padding ->
        val data = draft
        when {
            ui.loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { LoadingIndicator() }
            data == null -> Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Text(ui.error ?: stringResource(R.string.audio_tags_read_failed), color = MaterialTheme.colorScheme.error)
            }
            else -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (ui.readOnly) {
                    Text(
                        stringResource(R.string.audio_tags_readonly),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        Modifier.size(96.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bytes = artworkBytes
                        val bitmap = remember(bytes) {
                            bytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size) }.getOrNull() }
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.media_cover),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(96.dp),
                            )
                        } else {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            data.format.ifEmpty { item.extension.uppercase() },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val info = buildList {
                            if (data.audioLengthMs > 0) add("%d:%02d".format(data.audioLengthMs / 60000, (data.audioLengthMs / 1000) % 60))
                            if (data.bitRate > 0) add("${data.bitRate / 1000} kbps")
                            if (data.channels > 0) add("${data.channels} ch")
                            if (data.sampleRate > 0) add("${data.sampleRate} Hz")
                        }.joinToString(" · ")
                        if (info.isNotEmpty()) {
                            Text(info, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = { pickCover.open("image/*", File(item.path).parent) },
                                enabled = !ui.readOnly,
                            ) { Text(stringResource(R.string.audio_tags_pick_cover)) }
                            if (artworkBytes != null) {
                                TextButton(
                                    onClick = { artworkBytes = null; artworkMime = null },
                                    enabled = !ui.readOnly,
                                ) { Text(stringResource(R.string.audio_tags_remove_cover)) }
                            }
                        }
                    }
                }
                TagField(stringResource(R.string.audio_tags_field_title), data.title, !ui.readOnly) { draft = data.copy(title = it) }
                TagField(stringResource(R.string.audio_tags_field_artist), data.artist, !ui.readOnly) { draft = data.copy(artist = it) }
                TagField(stringResource(R.string.audio_tags_field_album), data.album, !ui.readOnly) { draft = data.copy(album = it) }
                TagField(stringResource(R.string.audio_tags_field_album_artist), data.albumArtist, !ui.readOnly) { draft = data.copy(albumArtist = it) }
                TagField(stringResource(R.string.audio_tags_field_composer), data.composer, !ui.readOnly) { draft = data.copy(composer = it) }
                TagField(stringResource(R.string.audio_tags_field_genre), data.genre, !ui.readOnly) { draft = data.copy(genre = it) }
                TagField(stringResource(R.string.audio_tags_field_year), data.year, !ui.readOnly) { draft = data.copy(year = it) }
                TagField(stringResource(R.string.audio_tags_field_track), data.track, !ui.readOnly) { draft = data.copy(track = it) }
                TagField(stringResource(R.string.audio_tags_field_disc), data.disc, !ui.readOnly) { draft = data.copy(disc = it) }
                TagField(stringResource(R.string.audio_tags_field_comment), data.comment, !ui.readOnly, lines = 3) { draft = data.copy(comment = it) }
                TagField(stringResource(R.string.audio_tags_field_lyrics), data.lyrics, !ui.readOnly, lines = 5) { draft = data.copy(lyrics = it) }
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(stringResource(R.string.common_unsaved_changes)) },
            text = { Text(stringResource(R.string.audio_tags_discard_hint)) },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false; onBack() }) {
                    Text(stringResource(R.string.common_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun TagField(label: String, value: String, enabled: Boolean, lines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = lines == 1,
        minLines = if (lines > 1) lines else 1,
        modifier = Modifier.fillMaxWidth(),
    )
}
