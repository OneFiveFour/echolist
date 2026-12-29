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
internal fun NotePreviewHeader() {

    val horizontalPadding = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = horizontalPadding,
                vertical = when {
                    EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
                    else -> EchoListTheme.dimensions.xl + EchoListTheme.dimensions.xs
                }
            ),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(EchoListTheme.dimensions.m),
                tint = EchoListTheme.echoListColorScheme.noteColor
            )
            Text(
                text = stringResource(Res.string.preview_note),
                style = EchoListTheme.typography.labelMedium,
                color = EchoListTheme.echoListColorScheme.noteColor
            )
        }
        Box {
            ElHorizontalDivider()
            if (!EchoListTheme.isDesktop) {
                Box(
                    modifier = Modifier.padding(start = horizontalPadding)
                        .size(
                            width = EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.xxs,
                            height = EchoListTheme.dimensions.xxs + EchoListTheme.dimensions.borderWidth
                        )
                        .background(EchoListTheme.echoListColorScheme.noteColor, CircleShape)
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
    modifier: Modifier = Modifier
) {
    val titleStyle = when {
        EchoListTheme.isDesktop -> EchoListTheme.typography.displayMedium
        else -> EchoListTheme.typography.headlineLarge
    }
    Box(modifier.fillMaxWidth()) {
        if (EchoListTheme.isDesktop) {
            Box(
                modifier = Modifier.offset(x = -EchoListTheme.dimensions.xxl)
                    .width(EchoListTheme.dimensions.xxs + EchoListTheme.dimensions.borderWidth)
                    .height(EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.iconMedium)
                    .background(EchoListTheme.echoListColorScheme.noteColor, CircleShape)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xl)) {
            ElIconContainer(
                accentColor = EchoListTheme.echoListColorScheme.noteColor,
                modifier = Modifier.size(if (EchoListTheme.isDesktop) EchoListTheme.dimensions.iconMedium else EchoListTheme.dimensions.iconSmall)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    modifier = Modifier.size(EchoListTheme.dimensions.l + EchoListTheme.dimensions.xxs)
                )
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = titleStyle,
                color = EchoListTheme.materialColors.onBackground
            )
            NotePreviewMetadata(updatedAt = updatedAt, blocks = blocks)
        }
    }
}
