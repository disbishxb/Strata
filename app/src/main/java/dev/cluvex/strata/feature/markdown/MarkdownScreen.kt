package dev.cluvex.strata.feature.markdown

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.compose.MarkdownElement
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.highlightedCodeBlock
import com.mikepenz.markdown.compose.elements.highlightedCodeFence
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.elements.MarkdownCheckBox
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.DefaultMarkdownTypography
import com.mikepenz.markdown.model.ImageData
import com.mikepenz.markdown.model.ImageTransformer
import com.mikepenz.markdown.model.MarkdownTypography
import com.mikepenz.markdown.model.State
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.markdown.MarkdownLink
import dev.cluvex.strata.core.markdown.MarkdownLinks
import dev.cluvex.strata.core.markdown.MarkdownOutline
import dev.cluvex.strata.ui.isolated
import kotlinx.coroutines.launch
import java.io.File
import dev.cluvex.strata.core.fs.LocalFileAccess
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.root.RootManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val MIN_ZOOM = 0.5f

private const val MAX_ZOOM = 2.0f

private const val ZOOM_STEP = 0.1f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MarkdownScreen(
    path: String,
    rootEnabled: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpenLocal: (FileItem) -> Unit,
    vm: MarkdownViewModel = viewModel(key = "markdown"),
) {
    LaunchedEffect(path) { vm.load(path, rootEnabled) }
    val s by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val folder = remember(path) { File(path).parent ?: "/" }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val listState = rememberLazyListState()
    var zoom by rememberSaveable { mutableStateOf(1f) }
    var zoomMenu by remember { mutableStateOf(false) }
    val outline = remember(s.document) {
        (s.document as? State.Success)?.let { MarkdownOutline.of(it) }.orEmpty()
    }
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    BackHandler(enabled = !drawerState.isOpen, onBack = onBack)

    fun say(text: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text)
        }
    }
    suspend fun exists(p: String): Boolean = withContext(Dispatchers.IO) {
        if (File(p).exists()) return@withContext true
        if (!rootEnabled) return@withContext false
        RootManager.access()?.let { access ->
            runCatching { access.file(p).exists() }.getOrDefault(false)
        } ?: false
    }

    val links = remember(folder) {
        object : UriHandler {
            override fun openUri(uri: String) {
                when (val link = MarkdownLinks.resolve(folder, uri)) {
                    is MarkdownLink.Web -> runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.uri)).addCategory(Intent.CATEGORY_BROWSABLE))
                    }.onFailure { say(tr(R.string.markdown_no_app, uri)) }
                    is MarkdownLink.LocalFile -> scope.launch {
                        if (!exists(link.path)) {
                            say(tr(R.string.markdown_not_found, link.path))
                            return@launch
                        }
                        val access = if (File(link.path).canRead() || !rootEnabled) LocalFileAccess
                            else RootManager.access() ?: LocalFileAccess
                        onOpenLocal(FileItem.of(File(link.path), access))
                    }
                    is MarkdownLink.Anchor -> say(tr(R.string.markdown_anchor_unsupported))
                    MarkdownLink.Unsupported -> say(tr(R.string.markdown_link_unsupported, uri))
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet {
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 20.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.markdown_outline),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { scope.launch { drawerState.close() } }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.common_close))
                    }
                }
                HorizontalDivider()
                if (outline.isEmpty()) {
                    Text(
                        stringResource(R.string.markdown_outline_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(outline) { heading ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch {
                                            drawerState.close()
                                            listState.animateScrollToItem(heading.index)
                                        }
                                    }
                                    .padding(start = (16 + (heading.level - 1) * 16).dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                            ) {
                                Text(
                                    heading.title,
                                    style = if (heading.level <= 2) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.testTag("markdown-screen"),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(isolated(File(path).name), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(stringResource(R.string.markdown_preview), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                    actions = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.AutoMirrored.Rounded.List, contentDescription = stringResource(R.string.markdown_outline))
                        }
                        Box {
                            IconButton(onClick = { zoomMenu = true }) {
                                Icon(Icons.Rounded.FormatSize, contentDescription = stringResource(R.string.markdown_text_size))
                            }
                            TextSizeMenu(
                                expanded = zoomMenu,
                                zoom = zoom,
                                onDismiss = { zoomMenu = false },
                                onZoom = { zoom = it.coerceIn(MIN_ZOOM, MAX_ZOOM) },
                            )
                        }
                        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.common_edit)) }
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            val document = s.document
            when {
                s.error != null -> Column(
                    Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(s.error!!, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onEdit) { Text(stringResource(R.string.markdown_open_in_editor)) }
                }
                document == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { LoadingIndicator() }
                else -> CompositionLocalProvider(LocalUriHandler provides links) {
                    val type = MaterialTheme.typography
                    val typography = markdownTypography(
                        h1 = type.headlineLarge, h2 = type.headlineMedium, h3 = type.headlineSmall,
                        h4 = type.titleLarge, h5 = type.titleMedium, h6 = type.titleSmall,
                    ).scaled(zoom)
                    Markdown(
                        state = document,
                        imageTransformer = remember(folder) { LocalImages(folder) },
                        typography = typography,
                        components = markdownComponents(
                            codeBlock = highlightedCodeBlock,
                            codeFence = highlightedCodeFence,
                            checkbox = { MarkdownCheckBox(it.content, it.node, it.typography.text) },
                        ),
                        modifier = Modifier.fillMaxSize().padding(padding),
                        success = { st, components, modifier ->
                            LazyColumn(
                                state = listState,
                                modifier = modifier.testTag("markdown-content"),
                                contentPadding = PaddingValues(16.dp),
                            ) {
                                items(st.node.children, key = { node -> node.startOffset }) { node ->
                                    MarkdownElement(node, components, st.content)
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TextSizeMenu(
    expanded: Boolean,
    zoom: Float,
    onDismiss: () -> Unit,
    onZoom: (Float) -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Row(
            Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onZoom(zoom - ZOOM_STEP) }, enabled = zoom > MIN_ZOOM) {
                Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.markdown_text_smaller))
            }
            Text(
                "${(zoom * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            IconButton(onClick = { onZoom(zoom + ZOOM_STEP) }, enabled = zoom < MAX_ZOOM) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.markdown_text_larger))
            }
        }
    }
}

private fun TextUnit.scaledBy(scale: Float): TextUnit =
    if (this == TextUnit.Unspecified) this else this * scale

private fun TextStyle.scaled(scale: Float): TextStyle =
    copy(fontSize = fontSize.scaledBy(scale), lineHeight = lineHeight.scaledBy(scale))

private fun MarkdownTypography.scaled(scale: Float): MarkdownTypography =
    if (scale == 1f) {
        this
    } else {
        DefaultMarkdownTypography(
            h1 = h1.scaled(scale),
            h2 = h2.scaled(scale),
            h3 = h3.scaled(scale),
            h4 = h4.scaled(scale),
            h5 = h5.scaled(scale),
            h6 = h6.scaled(scale),
            text = text.scaled(scale),
            code = code.scaled(scale),
            inlineCode = inlineCode.scaled(scale),
            quote = quote.scaled(scale),
            paragraph = paragraph.scaled(scale),
            ordered = ordered.scaled(scale),
            bullet = bullet.scaled(scale),
            list = list.scaled(scale),
            textLink = textLink,
            table = table.scaled(scale),
            alertTitle = alertTitle.scaled(scale),
        )
    }

private class LocalImages(private val folder: String) : ImageTransformer {
    @Composable
    override fun transform(link: String): ImageData {
        val path = MarkdownLinks.imagePath(folder, link)
            ?: return ImageData(rememberVectorPainter(Icons.Rounded.BrokenImage), contentDescription = stringResource(R.string.markdown_remote_image))
        val request = ImageRequest.Builder(LocalPlatformContext.current).data(File(path)).build()
        return ImageData(rememberAsyncImagePainter(request), contentDescription = File(path).name)
    }

    @Composable
    override fun intrinsicSize(painter: Painter): Size = Coil3ImageTransformerImpl.intrinsicSize(painter)
}
