package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import net.onefivefour.echolist.core.designsystem.ui.components.EditTitle
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
internal fun NotePreviewScreen(
    uiState: EditNoteUiState,
    onPreviewToggle: () -> Unit,
    onBeginEdit: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions

    Column(modifier = modifier.fillMaxSize().imePadding()) {
        EditTitle(
            textFieldState = uiState.titleState,
            requestFocus = uiState.isCreateMode
        )

        Surface(
            shape = EchoListTheme.shapes.medium,
            color = EchoListTheme.materialColors.surface,
            modifier = modifier
                .weight(1f)
                .border(
                    width = EchoListTheme.dimensions.borderWidth,
                    color = EchoListTheme.materialColors.surfaceVariant,
                    shape = EchoListTheme.shapes.medium
                )
        ) {
            Box(
                modifier = Modifier
                    .padding(dimensions.m)
                    .fillMaxSize()
            ) {
                if (uiState.isLoading) {
                    EditNoteLoading()
                } else {
                    EditNotePreview(uiState, onBeginEdit = onBeginEdit)
                }
            }
        }

        uiState.error?.let { errorMessage ->
            EditNoteError(errorMessage)
        }

        Spacer(modifier = Modifier.height(dimensions.m))

        EditNoteToolbar(
            onSaveClick = onSaveClick,
            onDeleteClick = onDeleteClick,
            onPreviewToggle = onPreviewToggle,
            uiState = uiState
        )
    }
}

@Preview
@Composable
private fun NotePreviewScreenPreview() {
    EchoListTheme {
        NotePreviewScreen(
            uiState = EditNoteUiState(
                titleState = TextFieldState(initialText = "Title"),
                contentState = TextFieldState(initialText = "Content"),
                mode = EditNoteMode.Edit(noteId = "preview-note-id"),
                isLoading = false,
                isSaving = false,
                isPreview = true
            ),

            onPreviewToggle = {},
            onSaveClick = {},
            onDeleteClick = {},
            onBeginEdit = {}
        )
    }
}