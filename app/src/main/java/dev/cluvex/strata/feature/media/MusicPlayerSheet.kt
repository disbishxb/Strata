package dev.cluvex.strata.feature.media

import dev.cluvex.strata.core.i18n.separator
import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.compose.material3.buttons.NextButton
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.buttons.PlaybackSpeedToggleButton
import androidx.media3.ui.compose.material3.buttons.PreviousButton
import androidx.media3.ui.compose.material3.buttons.RepeatButton
import androidx.media3.ui.compose.material3.buttons.ShuffleButton
import androidx.media3.ui.compose.material3.indicator.DurationText
import androidx.media3.ui.compose.material3.indicator.PositionText
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import dev.cluvex.strata.R
import dev.cluvex.strata.core.media.AudioTags
import dev.cluvex.strata.core.media.LyricLine
import dev.cluvex.strata.core.media.Lyrics
import dev.cluvex.strata.core.media.MediaFiles
import dev.cluvex.strata.core.media.MediaSiblings
import dev.cluvex.strata.core.media.ParsedLyrics
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.util.FileKind
import dev.cluvex.strata.ui.rememberSheetState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun rememberMediaController(): MediaController? {
    val context = LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ controller = runCatching { future.get() }.getOrNull() }, ContextCompat.getMainExecutor(context))
        onDispose {
            controller = null
            MediaController.releaseFuture(future)
        }
    }
    return controller
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun MusicPlayerSheet(item: FileItem, showHidden: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val controller = rememberMediaController()
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var metadata by remember { mutableStateOf(MediaMetadata.EMPTY) }
    var artwork by remember { mutableStateOf<ImageBitmap?>(null) }
    var mediaId by remember { mutableStateOf<String?>(null) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val showLyrics = pagerState.settledPage == 1
    var lyrics by remember { mutableStateOf<ParsedLyrics?>(null) }
    var position by remember { mutableLongStateOf(0L) }
    var follow by remember { mutableStateOf(true) }
    val lyricsList = rememberLazyListState()
    val dragging by lyricsList.interactionSource.collectIsDraggedAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(controller, item.path) {
        val c = controller ?: return@LaunchedEffect
        if (c.currentMediaItem?.mediaId == item.path) return@LaunchedEffect
        val access = item.access
        val cacheDir = File(context.cacheDir, "media").apply { mkdirs() }
        val list = withContext(Dispatchers.IO) { MediaSiblings.of(access.file(item.path), FileKind.AUDIO, showHidden) }
        val items = withContext(Dispatchers.IO) {
            list.files.map { songItem(it, MediaFiles.readable(it, access, cacheDir)) }
        }
        c.setMediaItems(items, list.start, 0L)
        c.prepare()
        c.play()
    }
    DisposableEffect(controller) {
        val c = controller
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaId = mediaItem?.mediaId
            }
            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                metadata = mediaMetadata
                artwork = mediaMetadata.artworkData?.let { bytes ->
                    runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
                }
            }
        }
        c?.addListener(listener)
        mediaId = c?.currentMediaItem?.mediaId
        c?.let { listener.onMediaMetadataChanged(it.mediaMetadata) }
        onDispose { c?.removeListener(listener) }
    }
    LaunchedEffect(mediaId) {
        val id = mediaId ?: return@LaunchedEffect
        lyrics = null
        follow = true
        val cacheDir = File(context.cacheDir, "media").apply { mkdirs() }
        lyrics = withContext(Dispatchers.IO) {
            runCatching {
                val song = File(id)
                val embedded = runCatching {
                    val local = MediaFiles.readable(song, item.access, cacheDir)
                    AudioTags.read(local).lyrics
                }.getOrNull()
                Lyrics.load(song, embedded) { sidecar ->
                    MediaFiles.readable(sidecar, item.access, cacheDir)
                }
            }.getOrDefault(ParsedLyrics())
        }
    }
    LaunchedEffect(controller) {
        val c = controller ?: return@LaunchedEffect
        while (true) {
            position = c.currentPosition.coerceAtLeast(0L)
            delay(120)
        }
    }
    val lines = lyrics?.lines.orEmpty()
    val synced = lyrics?.synced == true
    val currentIndex = if (synced && lines.isNotEmpty()) lines.indexOfLast { it.timeMs <= position } else -1
    LaunchedEffect(dragging) {
        if (dragging) follow = false
    }
    LaunchedEffect(currentIndex, follow, showLyrics) {
        if (showLyrics && follow && synced && currentIndex >= 0) {
            lyricsList.animateScrollToItem((currentIndex - 2).coerceAtLeast(0))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberSheetState(),
        modifier = Modifier.testTag("music-player"),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize(), overscrollEffect = null) { page ->
                    if (page == 0) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.size(200.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                val art = artwork
                                if (art != null) {
                                    Image(art, contentDescription = stringResource(R.string.media_cover), contentScale = ContentScale.Crop, modifier = Modifier.size(200.dp))
                                } else {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(72.dp))
                                }
                            }
                        }
                    } else {
                        Box(Modifier.fillMaxSize()) {
                            val parsed = lyrics
                            when {
                                parsed == null -> LoadingIndicator(Modifier.align(Alignment.Center))
                                parsed.isEmpty -> Column(
                                    Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(stringResource(R.string.media_lyrics_empty), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        stringResource(R.string.media_lyrics_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 6.dp, start = 16.dp, end = 16.dp),
                                    )
                                }
                                else -> LazyColumn(
                                    state = lyricsList,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(vertical = 96.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    itemsIndexed(lines) { index, line ->
                                        LyricRow(
                                            line = line,
                                            current = synced && index == currentIndex,
                                            enabled = synced,
                                            onClick = {
                                                controller?.seekTo(line.timeMs)
                                                follow = true
                                            },
                                        )
                                    }
                                }
                            }
                            if (!follow && synced && lines.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        follow = true
                                        if (currentIndex >= 0) {
                                            scope.launch { lyricsList.animateScrollToItem((currentIndex - 2).coerceAtLeast(0)) }
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 4.dp),
                                ) {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = stringResource(R.string.media_lyrics_back_to_current))
                                }
                            }
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(2) { page ->
                    Box(
                        Modifier
                            .size(28.dp)
                            .clickable { scope.launch { pagerState.animateScrollToPage(page) } },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .size(if (pagerState.currentPage == page) 9.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == page) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                ),
                        )
                    }
                }
            }
            val c = controller
            if (c == null) {
                LoadingIndicator()
                return@Column
            }
            Text(
                metadata.title?.toString() ?: metadata.displayTitle?.toString() ?: item.name.substringBeforeLast('.'),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = listOfNotNull(metadata.artist, metadata.albumTitle).joinToString(separator())
            if (subtitle.isNotEmpty()) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                ProgressSlider(c, Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth()) {
                    PositionText(c)
                    Spacer(Modifier.weight(1f))
                    DurationText(c)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ShuffleButton(c)
                    PreviousButton(c)
                    PlayPauseButton(c, Modifier.size(72.dp))
                    NextButton(c)
                    RepeatButton(c)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlaybackSpeedToggleButton(c)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { c.stop(); c.clearMediaItems(); onDismiss() }) { Text(stringResource(R.string.common_stop)) }
            }
        }
    }
}

@Composable
private fun LyricRow(line: LyricLine, current: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Text(
        line.text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
        color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 6.dp),
    )
}

private fun songItem(source: File, local: File): MediaItem = MediaItem.Builder()
    .setUri(android.net.Uri.fromFile(local))
    .setMediaId(source.path)
    .setMediaMetadata(MediaMetadata.Builder().setDisplayTitle(source.nameWithoutExtension).build())
    .build()
