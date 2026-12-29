package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.preview_note
import net.onefivefour.echolist.feature.note.ui.MarkdownBlock
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotePreviewHeader(isDesktop: Boolean) {
    val dimensions = EchoListTheme.dimensions
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val horizontalPadding = if (isDesktop) dimensions.xxxl + dimensions.xxl else dimensions.l + dimensions.xs
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = horizontalPadding,
                vertical = if (isDesktop) dimensions.xxl else dimensions.xl + dimensions.xs
            ),
            horizontalArrangement = Arrangement.spacedBy(dimensions.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(dimensions.m),
                tint = noteColor
            )
            Text(
                text = stringResource(Res.string.preview_note),
                style = EchoListTheme.typography.labelMedium,
                color = noteColor
            )
        }
        Box {
            ElHorizontalDivider()
            if (!isDesktop) {
                Box(
                    modifier = Modifier.padding(start = horizontalPadding)
                        .size(dimensions.iconMedium + dimensions.xxs, dimensions.xxs + dimensions.borderWidth)
                        .background(noteColor, CircleShape)
                )
            }
        }
    }
}

@Composable
internal fun NotePreviewHeading(
    title: String,
    updatedAt: Long?,
    blocks: List<MarkdownBlock>,
    isDesktop: Boolean,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val titleStyle = if (isDesktop) EchoListTheme.typography.displayMedium else EchoListTheme.typography.headlineLarge
    Box(modifier.fillMaxWidth()) {
        if (isDesktop) {
            Box(
                modifier = Modifier.offset(x = -dimensions.xxl)
                    .width(dimensions.xxs + dimensions.borderWidth)
                    .height(dimensions.xxxl + dimensions.iconMedium)
                    .background(noteColor, CircleShape)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.xl)) {
            ElIconContainer(
                accentColor = noteColor,
                modifier = Modifier.size(if (isDesktop) dimensions.iconMedium else dimensions.iconSmall)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.l + dimensions.xxs)
                )
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = titleStyle,
                color = colors.onBackground
            )
            NotePreviewMetadata(updatedAt = updatedAt, blocks = blocks)
        }
    }
}
