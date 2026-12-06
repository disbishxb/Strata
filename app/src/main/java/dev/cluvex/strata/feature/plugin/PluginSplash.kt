package dev.cluvex.strata.feature.plugin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.cluvex.strata.R
import dev.cluvex.strata.core.plugin.PluginRuntime
import kotlinx.coroutines.delay

@Composable
fun PluginSplashHost() {
    val spec = remember { PluginRuntime.splash() } ?: return
    var visible by remember { mutableStateOf(true) }
    var player by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    val appName = stringResource(R.string.app_name)
    val background = spec.color?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer
    val foreground = if (spec.color == null) MaterialTheme.colorScheme.onPrimaryContainer else Color.White

    LaunchedEffect(spec) {
        spec.sound?.let { file ->
            player = runCatching {
                android.media.MediaPlayer().apply {
                    setDataSource(file.path)
                    prepare()
                    start()
                }
            }.getOrNull()
        }
        delay(spec.durationMs.toLong())
        visible = false
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { player?.release() }
            player = null
        }
    }

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier.fillMaxSize().background(background).testTag("plugin-splash"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(32.dp),
            ) {
                spec.image?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        modifier = Modifier.size(140.dp),
                    )
                }
                Text(
                    spec.title ?: appName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = foreground,
                    textAlign = TextAlign.Center,
                )
                spec.subtitle?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = foreground,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
