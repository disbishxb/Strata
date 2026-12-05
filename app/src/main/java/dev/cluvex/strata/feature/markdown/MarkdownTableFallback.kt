package dev.cluvex.strata.feature.markdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.compose.components.MarkdownComponentModel
import com.mikepenz.markdown.utils.getUnescapedTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.ast.ASTNode

@Composable
internal fun MarkdownTableFallback(model: MarkdownComponentModel) {
    val content = model.content
    val baseStyle = model.typography.text
    val rows = model.node.children.filter { it.type == GFMElementTypes.HEADER || it.type == GFMElementTypes.ROW }
    if (rows.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        rows.forEachIndexed { index, row ->
            TableRow(
                row = row,
                content = content,
                header = row.type == GFMElementTypes.HEADER,
                style = baseStyle,
            )
            if (index == 0) HorizontalDivider()
        }
    }
}

@Composable
private fun TableRow(
    row: ASTNode,
    content: String,
    header: Boolean,
    style: androidx.compose.ui.text.TextStyle,
) {
    val cells = row.children.filter { it.type == GFMTokenTypes.CELL }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        cells.forEach { cell ->
            Text(
                text = cell.getUnescapedTextInNode(content).trim(),
                style = if (header) style.copy(fontWeight = FontWeight.Bold) else style,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = true),
            )
        }
    }
}
