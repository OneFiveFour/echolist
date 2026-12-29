package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Save
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_delete
import net.onefivefour.echolist.feature.note.resources.editor_edit
import net.onefivefour.echolist.feature.note.resources.editor_save
import net.onefivefour.echolist.feature.note.resources.editor_saving
import net.onefivefour.echolist.feature.note.ui.EditNoteUiState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotePreviewActions(
    uiState: EditNoteUiState,
    isDesktop: Boolean,
    onBeginEdit: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canInteract = !uiState.isLoading && !uiState.isSaving
    ElCard(
        modifier = modifier,
        shadowElevation = EchoListTheme.dimensions.m
    ) {
        Row(
            modifier = Modifier.padding(EchoListTheme.dimensions.xs),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val buttonModifier = when {
                isDesktop -> Modifier
                else -> Modifier.weight(1f)
            }

            NoteActionButton(
                label = stringResource(Res.string.editor_delete),
                icon = Icons.Outlined.Delete,
                onClick = onDeleteClick,
                isEnabled = canInteract && !uiState.isCreateMode,
                isDesktop = isDesktop,
                tone = NoteActionTone.Destructive,
                modifier = buttonModifier,
                hasBorder = false
            )
            NoteActionButton(
                label = stringResource(Res.string.editor_edit),
                icon = Icons.Outlined.Edit,
                onClick = onBeginEdit,
                isEnabled = canInteract,
                isDesktop = isDesktop,
                tone = NoteActionTone.Neutral,
                modifier = buttonModifier
            )
            NoteActionButton(
                label = stringResource(if (uiState.isSaving) Res.string.editor_saving else Res.string.editor_save),
                icon = Icons.Outlined.Save,
                onClick = onSaveClick,
                isEnabled = uiState.isSaveEnabled,
                isDesktop = isDesktop,
                tone = NoteActionTone.Filled,
                modifier = buttonModifier
            )
        }
    }
}
