package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElLoadingIndicator
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_title_placeholder
import net.onefivefour.echolist.feature.note.ui.EditNoteUiState
import net.onefivefour.echolist.feature.note.ui.MarkdownSubsetParser
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotePreviewScreen(
    uiState: EditNoteUiState,
    scrollState: LazyListState,
    onBeginEdit: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val dimensions = EchoListTheme.dimensions
    val markdown = uiState.contentState.text.toString()
    val blocks = remember(markdown) { MarkdownSubsetParser.parse(markdown) }
    val title = uiState.titleState.text.toString().ifBlank { stringResource(Res.string.editor_title_placeholder) }
    val canNavigateBack = !uiState.isSaving
    val actionPadding = if (isDesktop) dimensions.xl else dimensions.m

    Column(modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            NotePreviewHeader(isDesktop)
            ElLoadingIndicator(modifier = Modifier.fillMaxWidth().weight(1f))
        } else {
            NotePreviewArticle(
                title = title,
                document = blocks,
                updatedAt = uiState.updatedAt,
                isDesktop = isDesktop,
                scrollState = scrollState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
        uiState.error?.let { errorMessage ->
            Box(Modifier.padding(horizontal = actionPadding, vertical = dimensions.s)) {
                EditNoteError(errorMessage)
            }
        }

        if (isDesktop) {
            Box(Modifier.fillMaxWidth().padding(actionPadding)) {
                NotePreviewActions(
                    uiState = uiState,
                    isDesktop = true,
                    onBeginEdit = onBeginEdit,
                    onSaveClick = onSaveClick,
                    onDeleteClick = onDeleteClick,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.BottomEnd),
                    isEnabled = canNavigateBack
                )
            }
        } else {
            Box(
                Modifier.fillMaxWidth().padding(
                    start = actionPadding,
                    end = actionPadding + dimensions.s,
                    bottom = dimensions.m
                )
            ) {
                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    isEnabled = canNavigateBack
                )
            }
            NotePreviewActions(
                uiState = uiState,
                isDesktop = false,
                onBeginEdit = onBeginEdit,
                onSaveClick = onSaveClick,
                onDeleteClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth().padding(
                    start = actionPadding,
                    end = actionPadding,
                    bottom = dimensions.l
                )
            )
        }
    }
}
