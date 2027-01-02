// Adapted from Duck-Detector (Apache-2.0, Copyright 2026 Duck Apps Contributor).
package dev.cluvex.strata.feature.settings

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animate
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.cluvex.strata.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private const val MIN_WALL_ZOOM = 0.6f
private const val MAX_WALL_ZOOM = 3f
private const val DEFAULT_WALL_ZOOM = 1.5f
private val WallOffsetSaver = listSaver<Offset, Float>(
    save = { listOf(it.x, it.y) },
    restore = { Offset(it[0], it[1]) },
)

@Composable
internal fun ContributorWallCanvas(
    authors: List<AuthorProfile>,
    onSelect: (AuthorProfile) -> Unit,
    modifier: Modifier = Modifier,
    allowFullscreen: Boolean = true,
    fillHeight: Boolean = false,
    avatarSizeDp: Dp = 56.dp,
) {
    var zoom by rememberSaveable { mutableFloatStateOf(DEFAULT_WALL_ZOOM) }
    var offset by rememberSaveable(stateSaver = WallOffsetSaver) { mutableStateOf(Offset.Zero) }
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    var motionJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val decay = rememberSplineBasedDecay<Float>()
    val density = LocalDensity.current
    val geometry = remember(authors.size, density, avatarSizeDp) {
        with(density) { contributorWallGeometry(authors.size, avatarSizeDp.toPx(), 6.dp.toPx()) }
    }
    val detailsLabel = stringResource(R.string.settings_contributor_view)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val primary = MaterialTheme.colorScheme.primary

    BoxWithConstraints(modifier) {
        val canvasHeight = if (fillHeight) maxHeight else maxWidth.coerceAtMost(340.dp)
        val viewport = with(density) { Size(maxWidth.toPx(), canvasHeight.toPx()) }
        val inset = with(density) { 8.dp.toPx() }
        val available = Size(viewport.width - inset * 2, viewport.height - inset * 2)
        val fitScale = geometry.fitScale(available)
        val center = Offset(viewport.width / 2, viewport.height / 2)
        val scale = fitScale * zoom
        val nearestIndex = remember(offset, zoom, geometry, available, viewport) {
            val currentScale = geometry.fitScale(available) * zoom
            var best = 0
            var bestDistance = Float.MAX_VALUE
            geometry.centers.forEachIndexed { index, point ->
                val transformed = point * currentScale + offset
                val distance = transformed.x * transformed.x + transformed.y * transformed.y
                if (distance < bestDistance) {
                    bestDistance = distance
                    best = index
                }
            }
            best
        }
        val offCenter = offset.getDistance() > 12f || abs(zoom - DEFAULT_WALL_ZOOM) > 0.05f

        fun recenter() {
            motionJob?.cancel()
            val startOffset = offset
            val startZoom = zoom
            motionJob = scope.launch {
                animate(0f, 1f, animationSpec = tween(280)) { fraction, _ ->
                    offset = startOffset * (1f - fraction)
                    zoom = startZoom + (DEFAULT_WALL_ZOOM - startZoom) * fraction
                }
                offset = Offset.Zero
                zoom = DEFAULT_WALL_ZOOM
            }
        }

        LaunchedEffect(geometry, viewport) {
            motionJob?.cancel()
            offset = constrainWallOffset(offset, geometry.panLimit(available, fitScale * zoom))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .clipToBounds()
                .drawWithCache {
                    val glow = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.46f),
                        radius = size.minDimension * 0.58f,
                    )
                    onDrawBehind { drawRect(glow) }
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wallEdgeFade()
                    .pointerInput(geometry, viewport) {
                        val maximumVelocity = 6000.dp.toPx().let { Velocity(it, it) }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val stoppingMotion = motionJob?.isActive == true
                            motionJob?.cancel()
                            if (stoppingMotion) down.consume()
                            val tracker = VelocityTracker()
                            var trackedPosition = Offset.Zero
                            var pointerCount = 1
                            tracker.addPointerInputChange(down)
                            var rawOffset = unresistWallOffset(
                                offset, geometry.panLimit(available, fitScale * zoom), viewport,
                            )
                            var velocityHandoff: WallVelocityHandoff? = null
                            var releaseTimeMillis = down.uptimeMillis
                            var drag = Offset.Zero
                            var ownsGesture = stoppingMotion
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val pan = event.calculatePan()
                                val pressedCount = event.changes.count { it.pressed }
                                val previousEventTimeMillis = releaseTimeMillis
                                releaseTimeMillis = event.changes.first().uptimeMillis
                                if (pressedCount > 0 && pressedCount != pointerCount) {
                                    velocityHandoff = if (pointerCount > 1 && pressedCount == 1) {
                                        val velocity = tracker.calculateVelocity(maximumVelocity)
                                        WallVelocityHandoff(Offset(velocity.x, velocity.y), previousEventTimeMillis)
                                    } else null
                                    tracker.resetTracking()
                                    trackedPosition = Offset.Zero
                                }
                                if (pressedCount == 1 && pan != Offset.Zero) {
                                    velocityHandoff = null
                                }
                                if (pressedCount == 1 || pressedCount == 0 && pointerCount == 1) {
                                    val pointer = event.changes.firstOrNull { it.pressed }
                                        ?: event.changes.first { it.previousPressed }
                                    tracker.addPointerInputChange(pointer)
                                } else if (pressedCount > 1) {
                                    trackedPosition += pan
                                    tracker.addPosition(event.changes.first().uptimeMillis, trackedPosition)
                                }
                                pointerCount = pressedCount
                                drag += pan
                                if (pressedCount >= 2 || drag.getDistance() > viewConfiguration.touchSlop) {
                                    ownsGesture = true
                                }
                                if (ownsGesture) {
                                    val nextZoom = (zoom * event.calculateZoom()).coerceIn(MIN_WALL_ZOOM, MAX_WALL_ZOOM)
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    if (centroid != Offset.Unspecified) {
                                        rawOffset = zoomAround(rawOffset, centroid - center, pan, nextZoom / zoom)
                                    }
                                    zoom = nextZoom
                                    offset = resistWallOffset(
                                        rawOffset,
                                        geometry.panLimit(available, fitScale * zoom),
                                        viewport,
                                    )
                                    event.changes.forEach { it.consume() }
                                }
                            } while (event.changes.any { it.pressed })
                            if (ownsGesture) {
                                val velocity = tracker.calculateVelocity(maximumVelocity)
                                val releasedVelocity = velocityHandoff?.velocityAtRelease(releaseTimeMillis)
                                    ?: Offset(velocity.x, velocity.y)
                                val initialVelocity = releasedVelocity.let {
                                    if (it.getDistance() < 50.dp.toPx()) Offset.Zero else it
                                }
                                motionJob = scope.launch {
                                    settleContributorWall(
                                        initialOffset = offset,
                                        initialVelocity = initialVelocity,
                                        limit = geometry.panLimit(available, fitScale * zoom),
                                        viewport = viewport,
                                        decay = decay,
                                    ) { offset = it }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                authors.forEachIndexed { index, profile ->
                    key(profile.login) {
                        AuthorAvatar(
                            profile = profile,
                            modifier = Modifier
                                .size(avatarSizeDp)
                                .graphicsLayer {
                                    val bubble = wallBubbleTransform(geometry.centers[index] * scale + offset, viewport)
                                    scaleX = scale * bubble.scale
                                    scaleY = scaleX
                                    translationX = bubble.position.x
                                    translationY = bubble.position.y
                                }
                                .drawWithContent {
                                    drawContent()
                                    val centered = index == nearestIndex
                                    val strokeWidth = (if (centered) 2.dp else 0.8.dp).toPx()
                                    drawCircle(
                                        color = if (centered) primary.copy(alpha = 0.9f) else surfaceColor.copy(alpha = 0.55f),
                                        radius = (size.minDimension - strokeWidth) * 0.5f,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                }
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = detailsLabel,
                                    onClick = { onSelect(profile) },
                                )
                                .semantics { contentDescription = profile.name },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (offCenter) {
                    HiveIconButton(
                        icon = Icons.Rounded.MyLocation,
                        contentDescription = stringResource(R.string.settings_contributors_recenter),
                        onClick = ::recenter,
                    )
                }
                if (allowFullscreen) {
                    HiveIconButton(
                        icon = Icons.Rounded.Fullscreen,
                        contentDescription = stringResource(R.string.settings_contributors_fullscreen),
                        onClick = { fullscreen = true },
                    )
                }
            }

            val focused = authors.getOrNull(nearestIndex)
            if (focused != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .widthIn(max = 280.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClickLabel = detailsLabel) { onSelect(focused) },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AuthorAvatar(profile = focused, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f, fill = false)) {
                            Text(
                                text = focused.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "@${focused.login}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }

    if (fullscreen) {
        Dialog(
            onDismissRequest = { fullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize()) {
                    ContributorWallCanvas(
                        authors = authors,
                        onSelect = onSelect,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        allowFullscreen = false,
                        fillHeight = true,
                        avatarSizeDp = 64.dp,
                    )
                    HiveIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.common_close),
                        onClick = { fullscreen = false },
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HiveIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
internal fun AuthorAvatar(
    profile: AuthorProfile,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val avatarBitmap by produceState<ImageBitmap?>(null, profile.avatarAssetPath, context) {
        value = withContext(Dispatchers.IO) {
            profile.avatarAssetPath?.let { assetPath ->
                runCatching {
                    context.assets.open(assetPath).use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = avatarBitmap
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = profile.name.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}
