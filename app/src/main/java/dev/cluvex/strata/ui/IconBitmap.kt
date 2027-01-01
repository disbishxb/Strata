package dev.cluvex.strata.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection

/**
 * Rasterizes a Compose vector icon with the same rounded tile and inset used by
 * the explorer file rows, so shortcut icons can mirror the file-list icon.
 */
@Composable
fun rememberTileIconBitmap(icon: ImageVector, container: Color, content: Color, size: Int = 192): Bitmap? {
    val painter = rememberVectorPainter(icon)
    val density = LocalDensity.current
    return remember(icon, container, content, density, size) {
        runCatching {
            val image = ImageBitmap(size, size)
            val canvas = Canvas(image)
            CanvasDrawScope().draw(
                density = density,
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(size.toFloat(), size.toFloat()),
            ) {
                drawRoundRect(
                    color = container,
                    cornerRadius = CornerRadius(size * 0.24f, size * 0.24f),
                )
                val inset = size * 0.22f
                val glyph = size - inset * 2f
                translate(inset, inset) {
                    with(painter) {
                        draw(Size(glyph, glyph), colorFilter = ColorFilter.tint(content))
                    }
                }
            }
            image.asAndroidBitmap()
        }.getOrNull()
    }
}
