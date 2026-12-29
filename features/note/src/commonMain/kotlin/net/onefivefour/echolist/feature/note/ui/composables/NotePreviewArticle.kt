package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.preview_empty
import net.onefivefour.echolist.feature.note.ui.MarkdownBlock
import org.jetbrains.compose.resources.stringResource

private val articleMaxWidth = 760.dp

@Composable
internal fun NotePreviewArticle(
    title: String,
    markdownBlocks: List<MarkdownBlock>,
    updatedAt: Long?,
    isDesktop: Boolean,
    scrollState: LazyListState,
    modifier: Modifier = Modifier
) {
    val horizontalPadding = when {
        isDesktop -> EchoListTheme.dimensions.xxxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }
    val contentWidth = Modifier.padding(horizontal = horizontalPadding).widthIn(max = articleMaxWidth).fillMaxWidth()

    LazyColumn(
        modifier = modifier,
        state = scrollState,
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            bottom = when {
                isDesktop -> EchoListTheme.dimensions.xxxl * 2
                else -> EchoListTheme.dimensions.xxxl
            }
        ),
        verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xl)
    ) {
        item(key = "note-header") {
            NotePreviewHeader(isDesktop)
        }
        item(key = "note-heading") {
            NotePreviewHeading(
                title = title,
                updatedAt = updatedAt,
                blocks = markdownBlocks,
                isDesktop = isDesktop,
                modifier = contentWidth.padding(
                    top = when {
                        isDesktop -> EchoListTheme.dimensions.xxxl - EchoListTheme.dimensions.s
                        else -> EchoListTheme.dimensions.s
                    }
                )
            )
        }
        item(key = "note-divider") {
            ElHorizontalDivider(modifier = contentWidth.padding(vertical = EchoListTheme.dimensions.s))
        }

        if (markdownBlocks.isEmpty()) {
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

        items(markdownBlocks) { block ->
            MarkdownBlockPreview(block, isDesktop, contentWidth)
        }
    }
}
