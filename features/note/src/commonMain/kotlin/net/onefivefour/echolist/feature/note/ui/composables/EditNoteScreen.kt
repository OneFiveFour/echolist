package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.ui.EditNoteUiState
import net.onefivefour.echolist.feature.note.ui.MarkdownToolbarAction

private val editorMaxWidth = 1000.dp

@Composable
internal fun EditNoteScreen(
    uiState: EditNoteUiState,
    onPreviewToggle: () -> Unit,
    onToolbarAction: (MarkdownToolbarAction) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editorSidePadding = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }

    val footerSidePadding = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xl
        else -> EchoListTheme.dimensions.m
    }

    val contentFocusRequester = remember { FocusRequester() }

    val format: (MarkdownToolbarAction) -> Unit = { action ->
        onToolbarAction(action)
        contentFocusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        NoteEditorHeader()

        if (EchoListTheme.isDesktop) {
            NoteEditorActions(
                uiState = uiState,
                onPreview = onPreviewToggle,
                onSave = onSaveClick,
                onDelete = onDeleteClick,
                modifier = Modifier.padding(
                    horizontal = editorSidePadding,
                    vertical = EchoListTheme.dimensions.xl
                )
                    .widthIn(max = editorMaxWidth)
                    .fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .padding(
                    start = editorSidePadding,
                    end = editorSidePadding,
                    top = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.s else EchoListTheme.dimensions.l,
                    bottom = EchoListTheme.dimensions.m
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            NoteEditorContent(
                uiState = uiState,
                contentFocusRequester = contentFocusRequester,
                modifier = Modifier.widthIn(max = editorMaxWidth).fillMaxWidth()
            )
        }

        uiState.error?.let { errorMessage ->
            Box(
                Modifier.padding(
                    start = editorSidePadding,
                    end = editorSidePadding,
                    bottom = EchoListTheme.dimensions.s
                )
                    .widthIn(max = editorMaxWidth)
            ) {
                NoteError(errorMessage)
            }
        }

        if (EchoListTheme.isDesktop) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(
                    start = footerSidePadding,
                    end = footerSidePadding,
                    bottom = EchoListTheme.dimensions.xl
                )
            ) {
                MarkdownToolbar(
                    !uiState.isSaving,
                    format,
                    Modifier.align(Alignment.BottomCenter)
                )
                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.BottomEnd),
                    isEnabled = !uiState.isSaving
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = editorSidePadding,
                        end = editorSidePadding,
                        bottom = EchoListTheme.dimensions.m
                    )
            ) {
                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    isEnabled = !uiState.isSaving
                )
            }
            MarkdownToolbar(
                canFormat = !uiState.isSaving,
                onToolbarAction = format,
                modifier = Modifier.padding(horizontal = footerSidePadding).fillMaxWidth()
            )
            NoteEditorActions(
                uiState = uiState,
                onPreview = onPreviewToggle,
                onSave = onSaveClick,
                onDelete = onDeleteClick,
                modifier = Modifier
                    .padding(
                        start = footerSidePadding,
                        end = footerSidePadding,
                        top = EchoListTheme.dimensions.s,
                        bottom = EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
                    ).fillMaxWidth()
            )
        }
    }
}