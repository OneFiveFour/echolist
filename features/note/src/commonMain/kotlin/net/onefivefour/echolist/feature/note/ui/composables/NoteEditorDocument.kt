package net.onefivefour.echolist.feature.note.ui.composables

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.components.EditTitle
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_character_count
import net.onefivefour.echolist.feature.note.resources.editor_title_label
import net.onefivefour.echolist.feature.note.resources.editor_title_placeholder
import net.onefivefour.echolist.feature.note.ui.EditNoteUiState
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NoteEditorDocument(
    uiState: EditNoteUiState,
    contentFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val isDesktop = EchoListTheme.isDesktop
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    ElCard(modifier = modifier, shadowElevation = dimensions.s) {
        Column {
            Box(
                Modifier.fillMaxWidth().height(dimensions.xxs)
                    .background(colors.outlineVariant)
            )
            NoteEditorDocumentHeader(uiState, contentFocusRequester)
            ElHorizontalDivider()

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
    contentFocusRequester: FocusRequester
) {
    val isDesktop = EchoListTheme.isDesktop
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
        ElIconContainer(
            accentColor = noteColor,
            modifier = Modifier.size(if (isDesktop) dimensions.iconMedium + dimensions.xxs else dimensions.iconSmall)
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(dimensions.l + dimensions.xxs)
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
