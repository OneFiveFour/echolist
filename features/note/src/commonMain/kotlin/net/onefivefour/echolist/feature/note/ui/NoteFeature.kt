package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.onefivefour.echolist.core.files.domain.normalizePath
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_save_failed
import net.onefivefour.echolist.feature.note.resources.editor_title_required
import net.onefivefour.echolist.feature.note.ui.composables.EditNoteScreen
import net.onefivefour.echolist.feature.note.ui.composables.NotePreviewScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun NoteFeature(parentDir: String, noteId: String?, onBack: () -> Unit) {

    val resolvedNoteId = noteId?.takeIf { it.isNotBlank() }

    val mode = resolvedNoteId?.let(EditNoteMode::Edit)
        ?: EditNoteMode.Create(normalizePath(parentDir))

    val viewModel = koinViewModel<EditNoteViewModel>(
        key = "editNote-$parentDir-${resolvedNoteId.orEmpty()}"
    ) { parametersOf(mode) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.navigateBack.collect { onBack() }
    }

    val notePreviewScrollState = rememberLazyListState()
    val titleRequiredMessage = stringResource(Res.string.editor_title_required)
    val saveFailedMessage = stringResource(Res.string.editor_save_failed)
    val onBackClick = { viewModel.onBackClick(titleRequiredMessage, saveFailedMessage) }

    if (uiState.isPreview || uiState.isLoading) {
        NotePreviewScreen(
            uiState = uiState,
            scrollState = notePreviewScrollState,
            onBeginEdit = viewModel::onBeginEdit,
            onSaveClick = { viewModel.onSaveClick(saveFailedMessage) },
            onDeleteClick = viewModel::onDeleteClick,
            onBack = onBackClick
        )
    } else {
        EditNoteScreen(
            uiState = uiState,
            onPreviewToggle = viewModel::onPreviewToggle,
            onToolbarAction = viewModel::onToolbarAction,
            onSaveClick = { viewModel.onSaveClick(saveFailedMessage) },
            onDeleteClick = viewModel::onDeleteClick,
            onBack = onBackClick
        )
    }
}
