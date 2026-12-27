package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.components.EditTitle
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_character_count
import net.onefivefour.echolist.feature.note.resources.editor_title_label
import net.onefivefour.echolist.feature.note.resources.editor_title_placeholder
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NoteEditorDocument(
    uiState: EditNoteUiState,
    isDesktop: Boolean,
    contentFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    Surface(
        modifier = modifier,
        color = colors.surface,
        shape = EchoListTheme.shapes.extraLarge,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant),
        shadowElevation = dimensions.s
    ) {
        Column {
            Box(
                Modifier.fillMaxWidth().height(dimensions.xxs)
                    .background(colors.outlineVariant)
            )
            NoteEditorDocumentHeader(uiState, isDesktop, contentFocusRequester)
            HorizontalDivider(thickness = dimensions.borderWidth, color = colors.outlineVariant)

            EditNoteTextField(
                textFieldState = uiState.contentState,
                requestFocus = !uiState.isCreateMode,
                focusRequester = contentFocusRequester,
                isReadOnly = uiState.isSaving,
                modifier = Modifier.fillMaxWidth().padding(
                    horizontal = if (isDesktop) dimensions.xxl else dimensions.l,
                    vertical = if (isDesktop) dimensions.xxl else dimensions.l
                )
            )
        }
    }
}

@Composable
private fun NoteEditorDocumentHeader(
    uiState: EditNoteUiState,
    isDesktop: Boolean,
    contentFocusRequester: FocusRequester
) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val titleLabel = stringResource(Res.string.editor_title_label)
    val titleStyle = if (isDesktop) EchoListTheme.typography.titleMedium else EchoListTheme.typography.titleSmall
    Row(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = if (isDesktop) dimensions.xl else dimensions.m,
            vertical = if (isDesktop) dimensions.xl else dimensions.l + dimensions.xs
        ),
        horizontalArrangement = Arrangement.spacedBy(dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(if (isDesktop) dimensions.iconMedium + dimensions.xxs else dimensions.iconSmall)
                .background(noteColor.copy(alpha = 0.13f), EchoListTheme.shapes.medium),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(dimensions.l + dimensions.xxs),
                tint = noteColor
            )
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensions.xxs)) {
            Text(titleLabel, style = EchoListTheme.typography.labelSmall, color = noteColor)
            EditTitle(
                textFieldState = uiState.titleState,
                requestFocus = uiState.isCreateMode,
                onNext = { contentFocusRequester.requestFocus() },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = titleLabel },
                textStyle = titleStyle,
                isReadOnly = uiState.isSaving,
                placeholder = {
                    Text(
                        text = stringResource(Res.string.editor_title_placeholder),
                        style = titleStyle,
                        color = colors.onSurfaceVariant
                    )
                }
            )
        }

        if (isDesktop) {
            val characterCount = uiState.contentState.text.length
            Text(
                text = pluralStringResource(Res.plurals.editor_character_count, characterCount, characterCount),
                style = EchoListTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
