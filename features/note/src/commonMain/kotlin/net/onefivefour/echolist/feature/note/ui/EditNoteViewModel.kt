package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.onefivefour.echolist.feature.note.domain.model.CreateNoteParams
import net.onefivefour.echolist.feature.note.domain.model.UpdateNoteParams
import net.onefivefour.echolist.feature.note.domain.repository.NotesRepository

internal class EditNoteViewModel(
    private val mode: EditNoteMode,
    private val notesRepository: NotesRepository
) : ViewModel() {

    private data class NoteDraft(val title: String = "", val content: String = "")

    private var originalDraft = NoteDraft()
    private var isLeaving = false

    private val titleState = TextFieldState()

    val uiState: StateFlow<EditNoteUiState>
        field = MutableStateFlow(
            EditNoteUiState(
                titleState = titleState,
                mode = mode,
                isLoading = mode is EditNoteMode.Edit,
                isPreview = mode is EditNoteMode.Edit
            )
        )

    private val navigationEvents = Channel<Unit>(capacity = 1)
    val navigateBack = navigationEvents.receiveAsFlow()

    init {
        if (mode is EditNoteMode.Edit) {
            loadNote(mode.noteId)
        }
    }

    fun onPreviewToggle() {
        uiState.update { it.copy(isPreview = !it.isPreview) }
    }

    fun onBeginEdit() {
        uiState.update { it.copy(isPreview = false) }
    }

    fun onToolbarAction(action: MarkdownToolbarAction) {
        val contentState = uiState.value.contentState
        val text = contentState.text.toString()
        val formatted = MarkdownFormatter.apply(
            action = action,
            text = text,
            selection = contentState.selection
        )

        contentState.edit {
            replace(0, length, formatted.text)
            selection = TextRange(formatted.selectionStart, formatted.selectionEnd)
        }
    }

    fun onDeleteClick() {
        val editMode = uiState.value.mode as? EditNoteMode.Edit ?: return
        if (isLeaving || uiState.value.isLoading || uiState.value.isSaving) return

        uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            notesRepository.deleteNote(editMode.noteId).fold(
                onSuccess = {
                    uiState.update { it.copy(isSaving = false) }
                    leaveEditor()
                },
                onFailure = { e ->
                    uiState.update { it.copy(isSaving = false, error = e.message) }
                }
            )
        }
    }

    fun onBackFromEditor(titleRequiredMessage: String, saveFailedMessage: String) {
        if (isLeaving || uiState.value.isSaving) return

        val draft = currentDraft()
        when {
            uiState.value.isLoading || draft == originalDraft -> viewModelScope.launch { leaveEditor() }
            draft.title.isBlank() -> uiState.update { it.copy(error = titleRequiredMessage) }
            else -> save(draft, saveFailedMessage)
        }
    }

    fun onSaveClick(saveFailedMessage: String? = null) {
        if (isLeaving || !uiState.value.isSaveEnabled) return
        save(currentDraft(), saveFailedMessage)
    }

    private fun currentDraft() = NoteDraft(
        title = titleState.text.toString().trim(),
        content = uiState.value.contentState.text.toString()
    )

    private fun save(draft: NoteDraft, saveFailedMessage: String?) {
        val currentMode = uiState.value.mode
        uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            val result = when (currentMode) {
                is EditNoteMode.Create -> notesRepository.createNote(
                    CreateNoteParams(
                        title = draft.title,
                        content = draft.content,
                        parentDir = currentMode.parentDir
                    )
                )
                is EditNoteMode.Edit -> notesRepository.updateNote(
                    UpdateNoteParams(
                        id = currentMode.noteId,
                        title = draft.title,
                        content = draft.content
                    )
                )
            }
            result.fold(
                onSuccess = {
                    uiState.update { it.copy(isSaving = false) }
                    leaveEditor()
                },
                onFailure = { e ->
                    uiState.update { it.copy(isSaving = false, error = e.message ?: saveFailedMessage) }
                }
            )
        }
    }

    private suspend fun leaveEditor() {
        if (isLeaving) return
        isLeaving = true
        navigationEvents.send(Unit)
    }

    private fun loadNote(noteId: String) {
        viewModelScope.launch {
            val result = notesRepository.getNote(noteId)
            result.fold(
                onSuccess = { note ->
                    originalDraft = NoteDraft(note.title.trim(), note.content)
                    titleState.edit {
                        replace(0, length, note.title)
                    }
                    uiState.value.contentState.edit {
                        replace(0, length, note.content)
                        selection = TextRange(note.content.length)
                    }
                    uiState.update { it.copy(isLoading = false, error = null, updatedAt = note.updatedAt) }
                },
                onFailure = { e ->
                    uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }
}
