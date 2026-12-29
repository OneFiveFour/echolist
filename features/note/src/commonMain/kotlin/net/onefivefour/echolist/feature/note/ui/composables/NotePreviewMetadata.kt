package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import net.onefivefour.echolist.core.designsystem.ui.components.relativeDueDateText
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.preview_reading_minutes
import net.onefivefour.echolist.feature.note.resources.preview_updated_at
import net.onefivefour.echolist.feature.note.ui.MarkdownBlock
import net.onefivefour.echolist.feature.note.ui.MarkdownInline
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

private const val wordsPerMinute = 200

@Composable
internal fun NotePreviewMetadata(
    updatedAt: Long?,
    blocks: List<MarkdownBlock>,
    modifier: Modifier = Modifier
) {
    val minutes = remember(blocks) { estimateReadingMinutes(blocks) }
    val updatedLabel = updatedAt?.takeIf { it > 0 }?.let {
        val timeZone = TimeZone.currentSystemDefault()
        val timestamp = Instant.fromEpochMilliseconds(it).toLocalDateTime(timeZone)
        val time = "${timestamp.hour.toString().padStart(2, '0')}:${timestamp.minute.toString().padStart(2, '0')}"
        stringResource(
            Res.string.preview_updated_at,
            relativeDueDateText(timestamp.date, Clock.System.todayIn(timeZone)),
            time
        )
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m)
    ) {
        if (updatedLabel != null) PreviewMetadataLabel(updatedLabel)
        if (updatedLabel != null && minutes > 0) PreviewMetadataLabel("•")
        if (minutes > 0) {
            PreviewMetadataLabel(pluralStringResource(Res.plurals.preview_reading_minutes, minutes, minutes))
        }
    }
}

@Composable
private fun PreviewMetadataLabel(text: String) {
    Text(
        text = text,
        style = EchoListTheme.typography.labelSmall,
        color = EchoListTheme.materialColors.onSurfaceVariant
    )
}

internal fun estimateReadingMinutes(blocks: List<MarkdownBlock>): Int {
    val wordCount = blocks.sumOf { block ->
        when (block) {
            is MarkdownBlock.Heading -> countWords(block.content)
            is MarkdownBlock.Paragraph -> countWords(block.content)
            is MarkdownBlock.BulletList -> block.items.sumOf(::countWords)
            is MarkdownBlock.Checklist -> block.items.sumOf { countWords(it.content) }
            is MarkdownBlock.Quote -> countWords(block.text) + countWords(block.attribution.orEmpty())
            MarkdownBlock.Divider -> 0
        }
    }
    return (wordCount + wordsPerMinute - 1) / wordsPerMinute
}

private val nonWhitespace = Regex("\\S+")

private fun countWords(inlines: List<MarkdownInline>): Int =
    nonWhitespace.findAll(buildString { appendReadableText(inlines) }).count()

private fun StringBuilder.appendReadableText(inlines: List<MarkdownInline>) {
    inlines.forEach { inline ->
        when (inline) {
            is MarkdownInline.Text -> append(inline.value)
            is MarkdownInline.Bold -> appendReadableText(inline.content)
            is MarkdownInline.Italic -> appendReadableText(inline.content)
            is MarkdownInline.Link -> append(inline.label)
        }
    }
}
