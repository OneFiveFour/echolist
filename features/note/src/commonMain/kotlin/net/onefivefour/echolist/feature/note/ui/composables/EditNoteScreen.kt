package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_editing
import org.jetbrains.compose.resources.stringResource

private val editorMaxWidth = 1000.dp

@Composable
internal fun EditNoteScreen(
    uiState: net.onefivefour.echolist.feature.note.ui.EditNoteUiState,
    onPreviewToggle: () -> Unit,
    onToolbarAction: (net.onefivefour.echolist.feature.note.ui.MarkdownToolbarAction) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val dimensions = EchoListTheme.dimensions
    val editorSidePadding = if (isDesktop) dimensions.xxxl else dimensions.l + dimensions.xs
    val footerSidePadding = if (isDesktop) dimensions.xl else dimensions.m
    val contentFocusRequester = remember { FocusRequester() }
    val format: (net.onefivefour.echolist.feature.note.ui.MarkdownToolbarAction) -> Unit = { action ->
        onToolbarAction(action)
        contentFocusRequester.requestFocus()
    }

    Column(modifier = modifier.fillMaxSize().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        NoteEditorHeader(isDesktop)

        if (isDesktop) {
            NoteEditorActions(
                uiState = uiState,
                isDesktop = true,
                onPreview = onPreviewToggle,
                onSave = onSaveClick,
                onDelete = onDeleteClick,
                modifier = Modifier.padding(
                    horizontal = editorSidePadding,
                    vertical = dimensions.xl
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
                    top = if (isDesktop) dimensions.s else dimensions.l,
                    bottom = dimensions.m
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            NoteEditorDocument(
                uiState = uiState,
                isDesktop = isDesktop,
                contentFocusRequester = contentFocusRequester,
                modifier = Modifier.widthIn(max = editorMaxWidth).fillMaxWidth()
            )
        }

        uiState.error?.let { errorMessage ->
            Box(
                Modifier.padding(start = editorSidePadding, end = editorSidePadding, bottom = dimensions.s)
                    .widthIn(max = editorMaxWidth)
            ) {
                EditNoteError(errorMessage)
            }
        }

        if (isDesktop) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(
                    start = footerSidePadding,
                    end = footerSidePadding,
                    bottom = dimensions.xl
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
                Modifier.fillMaxWidth()
                    .padding(start = editorSidePadding, end = editorSidePadding, bottom = dimensions.m)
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
                isDesktop = false,
                onPreview = onPreviewToggle,
                onSave = onSaveClick,
                onDelete = onDeleteClick,
                modifier = Modifier.padding(
                    start = footerSidePadding,
                    end = footerSidePadding,
                    top = dimensions.s,
                    bottom = dimensions.l + dimensions.xs
                ).fillMaxWidth()
            )
        }
    }
}

@Composable
private fun NoteEditorHeader(isDesktop: Boolean) {
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val dimensions = EchoListTheme.dimensions
    Row(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = if (isDesktop) dimensions.xxxl + dimensions.xxl else dimensions.l + dimensions.xs,
            vertical = if (isDesktop) dimensions.xxl else dimensions.xl + dimensions.xs
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            modifier = Modifier.size(dimensions.l),
            tint = noteColor
        )
        Text(
            text = stringResource(Res.string.editor_editing),
            modifier = Modifier.padding(start = dimensions.xs),
            style = EchoListTheme.typography.labelMedium,
            color = noteColor
        )
    }
    ElHorizontalDivider()
}
