package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.preview_empty
import org.jetbrains.compose.resources.stringResource

private val articleMaxWidth = 760.dp

@Composable
internal fun NotePreviewArticle(
    title: String,
    document: List<MarkdownBlock>,
    updatedAt: Long?,
    isDesktop: Boolean,
    scrollState: LazyListState,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    val horizontalPadding = if (isDesktop) dimensions.xxxl else dimensions.l + dimensions.xs
    val contentWidth = Modifier.padding(horizontal = horizontalPadding).widthIn(max = articleMaxWidth).fillMaxWidth()

    LazyColumn(
        modifier = modifier,
        state = scrollState,
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = if (isDesktop) dimensions.xxxl * 2 else dimensions.xxxl),
        verticalArrangement = Arrangement.spacedBy(dimensions.xl)
    ) {
        item(key = "note-header") {
            NotePreviewHeader(isDesktop)
        }
        item(key = "note-heading") {
            NotePreviewHeading(
                title = title,
                updatedAt = updatedAt,
                blocks = document,
                isDesktop = isDesktop,
                modifier = contentWidth.padding(top = if (isDesktop) dimensions.xxxl - dimensions.s else dimensions.s)
            )
        }
        item(key = "note-divider") {
            HorizontalDivider(
                modifier = contentWidth.padding(vertical = dimensions.s),
                thickness = dimensions.borderWidth,
                color = EchoListTheme.materialColors.outlineVariant
            )
        }

        if (document.isEmpty()) {
            item {
                Box(contentWidth) {
                    Text(
                        text = stringResource(Res.string.preview_empty),
                        style = EchoListTheme.typography.bodyMedium,
                        color = EchoListTheme.materialColors.onSurfaceVariant
                    )
                }
            }
        }

        items(document) { block ->
            MarkdownBlockPreview(block, isDesktop, contentWidth)
        }
    }
}
