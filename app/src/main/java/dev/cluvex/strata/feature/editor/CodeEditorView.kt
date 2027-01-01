package dev.cluvex.strata.feature.editor

import android.graphics.Typeface
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import dev.cluvex.strata.ui.theme.LocalActiveFontFile
import io.github.rosemoe.sora.widget.CodeEditor

const val CODE_EDITOR_TAG = "strata-code-editor"

@Composable
fun CodeEditorView(controller: EditorController, modifier: Modifier = Modifier) {
    val fontPath = LocalActiveFontFile.current
    val typeface = remember(fontPath) {
        fontPath?.let { path -> runCatching { Typeface.createFromFile(path) }.getOrNull() } ?: Typeface.MONOSPACE
    }
    AndroidView(
        factory = { context ->
            CodeEditor(context).apply {
                tag = CODE_EDITOR_TAG
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                textDirection = View.TEXT_DIRECTION_LTR
                typefaceText = typeface
                typefaceLineNumber = typeface
                isHighlightCurrentLine = true
                isCursorAnimationEnabled = true
                setScalable(true)
                setScrollBarEnabled(false)
                setHorizontalScrollBarEnabled(false)
                setVerticalScrollBarEnabled(false)
                props.stickyScroll = true
                props.symbolPairAutoCompletion = true
                props.autoIndent = true
                props.highlightMatchingDelimiters = true
                controller.attach(this)
            }
        },
        update = { view ->
            if (view.typefaceText != typeface) {
                view.typefaceText = typeface
                view.typefaceLineNumber = typeface
            }
        },
        modifier = modifier,
        onRelease = { view ->
            controller.detach()
            view.release()
        },
    )
}
