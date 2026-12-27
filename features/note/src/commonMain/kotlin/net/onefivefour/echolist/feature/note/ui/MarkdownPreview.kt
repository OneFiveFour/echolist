package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.em
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.format_check_box_checked
import net.onefivefour.echolist.feature.note.resources.format_check_box_unchecked
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun MarkdownBlockPreview(
    block: MarkdownBlock,
    isDesktop: Boolean,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    when (block) {
        is MarkdownBlock.Heading -> MarkdownText(
            inlines = block.content,
            modifier = modifier.padding(top = dimensions.m).semantics { heading() },
            style = when (block.level) {
                1 -> EchoListTheme.typography.headlineSmall
                2 -> EchoListTheme.typography.titleLarge
                else -> EchoListTheme.typography.titleMedium
            }
        )

        is MarkdownBlock.Paragraph -> MarkdownText(inlines = block.content, modifier = modifier)

        is MarkdownBlock.BulletList -> Column(
            modifier = modifier.fillMaxWidth().padding(start = dimensions.xxl),
            verticalArrangement = Arrangement.spacedBy(if (isDesktop) dimensions.m else dimensions.s)
        ) {
            block.items.forEach { MarkdownText(it) }
        }

        is MarkdownBlock.Checklist -> MarkdownChecklist(block.items, modifier)

        is MarkdownBlock.Quote -> MarkdownQuote(block, isDesktop, modifier)

        MarkdownBlock.Divider -> HorizontalDivider(
            modifier = modifier.padding(vertical = dimensions.s),
            thickness = dimensions.borderWidth,
            color = EchoListTheme.materialColors.outlineVariant
        )
    }
}

@Composable
private fun MarkdownChecklist(items: List<ChecklistItem>, modifier: Modifier = Modifier) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = dimensions.l, vertical = dimensions.xl),
            verticalArrangement = Arrangement.spacedBy(dimensions.l)
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(item.isChecked)
                    },
                    horizontalArrangement = Arrangement.spacedBy(dimensions.m),
                    verticalAlignment = Alignment.Top
                ) {
                    val checkboxIcon = if (item.isChecked) {
                        Res.drawable.format_check_box_checked
                    } else {
                        Res.drawable.format_check_box_unchecked
                    }
                    Icon(
                        painter = painterResource(checkboxIcon),
                        contentDescription = null,
                        modifier = Modifier.padding(top = dimensions.xs).size(dimensions.l + dimensions.xxs),
                        tint = if (item.isChecked) noteColor else colors.outline
                    )
                    MarkdownText(item.content, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MarkdownQuote(block: MarkdownBlock.Quote, isDesktop: Boolean, modifier: Modifier = Modifier) {
    val dimensions = EchoListTheme.dimensions
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val quoteBackground = noteColor.copy(alpha = 0.08f).compositeOver(EchoListTheme.materialColors.surface)
    Box(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = dimensions.l, bottomEnd = dimensions.l))
            .background(quoteBackground)
    ) {
        Box(Modifier.matchParentSize()) {
            Box(Modifier.fillMaxHeight().width(dimensions.xxs + dimensions.borderWidth).background(noteColor))
        }
        Column(
            modifier = Modifier.padding(
                horizontal = if (isDesktop) dimensions.xxl else dimensions.xl,
                vertical = dimensions.xl
            ),
            verticalArrangement = Arrangement.spacedBy(dimensions.s)
        ) {
            MarkdownText(block.text, style = EchoListTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
            block.attribution?.let {
                MarkdownText(
                    inlines = it,
                    style = EchoListTheme.typography.bodySmall,
                    color = EchoListTheme.materialColors.onSurfaceVariant
                )
            }
        }
    }
}

private const val linkIconId = "note-link-icon"

@Composable
internal fun MarkdownText(
    inlines: List<MarkdownInline>,
    modifier: Modifier = Modifier,
    style: TextStyle = EchoListTheme.typography.bodyLarge,
    color: Color = EchoListTheme.materialColors.onBackground
) {
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val secondaryColor = EchoListTheme.materialColors.onSurfaceVariant
    val text = buildAnnotatedString { appendInlines(inlines, noteColor, secondaryColor) }

    Text(
        text = text,
        style = style,
        color = color,
        modifier = modifier,
        inlineContent = mapOf(
            linkIconId to InlineTextContent(Placeholder(0.9.em, 0.9.em, PlaceholderVerticalAlign.TextCenter)) {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                    tint = noteColor
                )
            }
        )
    )
}

private fun AnnotatedString.Builder.appendInlines(
    inlines: List<MarkdownInline>,
    noteColor: Color,
    secondaryColor: Color
) {
    inlines.forEach { inline ->
        when (inline) {
            is MarkdownInline.Text -> append(inline.value)
            is MarkdownInline.Bold -> {
                pushStyle(SpanStyle(color = noteColor, fontWeight = FontWeight.Bold))
                appendInlines(inline.content, noteColor, secondaryColor)
                pop()
            }
            is MarkdownInline.Italic -> {
                pushStyle(SpanStyle(color = secondaryColor, fontStyle = FontStyle.Italic))
                appendInlines(inline.content, noteColor, secondaryColor)
                pop()
            }
            is MarkdownInline.Link -> withLink(
                LinkAnnotation.Url(
                    url = inline.url,
                    styles = TextLinkStyles(style = SpanStyle(color = noteColor, fontWeight = FontWeight.SemiBold))
                )
            ) {
                appendInlineContent(linkIconId, alternateText = "\u00A0")
                append(inline.label)
            }
        }
    }
}

@Composable
internal fun MarkdownPreview(document: String, modifier: Modifier = Modifier) {
    val blocks = androidx.compose.runtime.remember(document) { MarkdownSubsetParser.parse(document) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m)) {
        blocks.forEach { MarkdownBlockPreview(it, isDesktop = false) }
    }
}
