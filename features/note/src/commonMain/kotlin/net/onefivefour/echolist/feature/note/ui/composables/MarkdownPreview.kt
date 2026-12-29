package net.onefivefour.echolist.feature.note.ui.composables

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
import androidx.compose.material3.Icon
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
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.format_check_box_checked
import net.onefivefour.echolist.feature.note.resources.format_check_box_unchecked
import net.onefivefour.echolist.feature.note.ui.ChecklistItem
import net.onefivefour.echolist.feature.note.ui.MarkdownBlock
import net.onefivefour.echolist.feature.note.ui.MarkdownInline
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun MarkdownBlockPreview(
    block: MarkdownBlock,
    modifier: Modifier = Modifier
) {
    when (block) {
        is MarkdownBlock.Heading -> MarkdownText(
            inlines = block.content,
            modifier = modifier.padding(top = EchoListTheme.dimensions.m).semantics { heading() },
            style = when (block.level) {
                1 -> EchoListTheme.typography.headlineSmall
                2 -> EchoListTheme.typography.titleLarge
                else -> EchoListTheme.typography.titleMedium
            }
        )

        is MarkdownBlock.Paragraph -> MarkdownText(inlines = block.content, modifier = modifier)

        is MarkdownBlock.BulletList -> Column(
            modifier = modifier.fillMaxWidth().padding(start = EchoListTheme.dimensions.xxl),
            verticalArrangement = Arrangement.spacedBy(if (EchoListTheme.isDesktop) EchoListTheme.dimensions.m else EchoListTheme.dimensions.s)
        ) {
            block.items.forEach { MarkdownText(it) }
        }

        is MarkdownBlock.Checklist -> MarkdownChecklist(block.items, modifier)

        is MarkdownBlock.Quote -> MarkdownQuote(block, modifier)

        MarkdownBlock.Divider -> ElHorizontalDivider(modifier = modifier.padding(vertical = EchoListTheme.dimensions.s))
    }
}

@Composable
private fun MarkdownChecklist(items: List<ChecklistItem>, modifier: Modifier = Modifier) {
    ElCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = EchoListTheme.dimensions.l, vertical = EchoListTheme.dimensions.xl),
            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(item.isChecked)
                    },
                    horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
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
                        modifier = Modifier.padding(top = EchoListTheme.dimensions.xs).size(EchoListTheme.dimensions.l + EchoListTheme.dimensions.xxs),
                        tint = when {
                            item.isChecked -> EchoListTheme.echoListColorScheme.noteColor
                            else -> EchoListTheme.materialColors.outline
                        }
                    )
                    MarkdownText(item.content, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MarkdownQuote(block: MarkdownBlock.Quote, modifier: Modifier = Modifier) {
    val quoteBackground = EchoListTheme.echoListColorScheme.noteColor.copy(alpha = 0.08f).compositeOver(EchoListTheme.materialColors.surface)
    Box(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = EchoListTheme.dimensions.l, bottomEnd = EchoListTheme.dimensions.l))
            .background(quoteBackground)
    ) {
        Box(Modifier.matchParentSize()) {
            Box(Modifier.fillMaxHeight().width(EchoListTheme.dimensions.xxs + EchoListTheme.dimensions.borderWidth).background(EchoListTheme.echoListColorScheme.noteColor))
        }
        Column(
            modifier = Modifier.padding(
                horizontal = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xxl else EchoListTheme.dimensions.xl,
                vertical = EchoListTheme.dimensions.xl
            ),
            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s)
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
    val text = buildAnnotatedString { appendInlines(inlines, EchoListTheme.echoListColorScheme.noteColor, EchoListTheme.materialColors.onSurfaceVariant) }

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
                    tint = EchoListTheme.echoListColorScheme.noteColor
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
