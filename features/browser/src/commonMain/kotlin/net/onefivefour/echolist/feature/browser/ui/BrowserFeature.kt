package net.onefivefour.echolist.feature.browser.ui

import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import net.onefivefour.echolist.core.session.domain.SessionManager
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BrowserFeature(
    selectedFolder: String,
    navToFolder: (String) -> Unit,
    navToNote: (String?) -> Unit,
    navToTaskList: (String?) -> Unit,
    onDestinationClick: (Destination) -> Unit,
    onFolderDeleted: () -> Unit = {}
) {
    val browserViewModel = koinViewModel<BrowserViewModel>(key = selectedFolder) {
        parametersOf(selectedFolder)
    }

    val sessionManager = koinInject<SessionManager>()

    val browserUiState by browserViewModel.uiState.collectAsStateWithLifecycle()

    val isSaving = browserUiState.folderDraft?.isSaving == true

    LaunchedEffect(Unit) {
        browserViewModel.clearErrorAndReload()
    }

    LaunchedEffect(browserViewModel) {
        browserViewModel.navigateBack.collect {
            onFolderDeleted()
        }
    }

    // Swallow system back while a folder is being saved so the entry is not popped mid-request.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = isSaving,
        onBackCompleted = {}
    )

    // A covered or removed browser must not keep an open folder draft.
    DisposableEffect(browserViewModel) {
        onDispose { browserViewModel.dismissFolderDraft() }
    }

    fun leaveBrowserWith(action: () -> Unit) {
        if (browserViewModel.uiState.value.folderDraft?.isSaving == true) {
            return
        }
        browserViewModel.dismissFolderDraft()
        action()
    }

    BrowserScreen(
        browserUiState = browserUiState,

        createItemCallbacks = CreateItemCallbacks(
            onCreateFolder = browserViewModel::startFolderDraft,
            onCreateNote = { leaveBrowserWith { navToNote(null) } },
            onCreateTaskList = { leaveBrowserWith { navToTaskList(null) } }
        ),

        onConfirmFolderDraft = browserViewModel::confirmFolderDraft,
        onDismissFolderDraft = browserViewModel::dismissFolderDraft,

        onFolderNameChange = browserViewModel::onFolderNameChange,
        onDeleteCurrentFolder = browserViewModel::onDeleteCurrentFolder,
        onFolderLongClick = browserViewModel::startFolderRename,
        onFolderClick = { path -> leaveBrowserWith { navToFolder(path) } },
        onNoteClick = { noteId -> leaveBrowserWith { navToNote(noteId) } },
        onTaskListClick = { taskListId -> leaveBrowserWith { navToTaskList(taskListId) } },

        onDestinationClick = { destination ->
            if (destination != Destination.Browse) {
                leaveBrowserWith { onDestinationClick(destination) }
            }
        },

        onRefresh = browserViewModel::refresh,

        onLogout = { leaveBrowserWith(sessionManager::logout) }
    )
}