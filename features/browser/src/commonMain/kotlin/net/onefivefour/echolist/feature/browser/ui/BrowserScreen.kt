package net.onefivefour.echolist.feature.browser.ui

import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewDesktopLightDark
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewPhoneLightDark
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.desktop.DesktopBrowserHeading
import net.onefivefour.echolist.feature.browser.ui.phone.PhoneBrowserHeading

@Composable
internal fun BrowserScreen(
    browserUiState: BrowserUiState,
    createItemCallbacks: CreateItemCallbacks = CreateItemCallbacks(),
    onDestinationClick: (Destination) -> Unit = {},
    onRefresh: () -> Unit = {},
    onConfirmFolderDraft: () -> Unit = {},
    onDismissFolderDraft: () -> Unit = {},
    onFolderNameChange: (String) -> Unit = {},
    onDeleteCurrentFolder: () -> Unit = {},
    onFolderClick: (path: String) -> Unit = {},
    onFolderLongClick: (path: String) -> Unit = {},
    onNoteClick: (noteId: String) -> Unit = {},
    onTaskListClick: (taskListId: String) -> Unit = {},
    onLogout: (() -> Unit)? = null
) {
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    val gridState = rememberLazyGridState()

    val toolbar: @Composable () -> Unit = {
        BrowserToolbar(
            browserUiState = browserUiState,
            heading = {
                when {
                    isDesktop -> DesktopBrowserHeading(browserUiState.breadcrumbs)
                    else -> PhoneBrowserHeading(browserUiState.breadcrumbs, onFolderClick)
                }
            },
            onDeleteCurrentFolderClick = onDeleteCurrentFolder,
            onLogoutClick = onLogout
        )
    }

    val files: @Composable (PaddingValues) -> Unit = { contentPadding ->
        PullToRefreshBox(
            isRefreshing = browserUiState.isRefreshing,
            onRefresh = onRefresh
        ) {
            FileOverview(
                fileEntries = browserUiState.fileEntries,
                isLoading = browserUiState.isLoading,
                errorMessage = browserUiState.error?.let { browserErrorMessage(it) },
                onFolderClick = onFolderClick,
                onFolderLongClick = onFolderLongClick,
                onNoteClick = onNoteClick,
                onTaskClick = onTaskListClick,
                isDesktop = isDesktop,
                gridState = gridState,
                contentPadding = contentPadding,
                folderDraft = browserUiState.folderDraft,
                onFolderNameChange = onFolderNameChange,
                onConfirmFolder = onConfirmFolderDraft,
                onCancelFolder = onDismissFolderDraft
            )
        }
    }

    MainNavigation(
        selectedDestination = Destination.Browse,
        onDestinationClick = onDestinationClick,
        isDesktop = isDesktop,
        modifier = when {
            browserUiState.folderDraft != null -> Modifier.imePadding()
            else -> Modifier
        },
        browserUiState = browserUiState,
        createItemCallbacks = createItemCallbacks,
        onFolderClick = onFolderClick
    ) {
        BrowserLayout(
            isDesktop = isDesktop,
            createItemCallbacks = createItemCallbacks,
            toolbar = toolbar,
            content = files
        )
    }
}

@PreviewPhoneLightDark
@Composable
private fun BrowserScreenPhonePreview() {
    EchoListTheme {
        BrowserScreen(
            browserUiState = browserPreviewState,
            onLogout = { }
        )
    }
}

@PreviewPhoneLightDark
@Composable
private fun BrowserScreenPhoneHomePreview() {
    EchoListTheme {
        BrowserScreen(
            browserUiState = browserPreviewState.copy(
                breadcrumbs = listOf(
                    BreadcrumbItem("Home", "")
                )
            ),
            onLogout = { }
        )
    }
}

@PreviewDesktopLightDark
@Composable
private fun BrowserScreenDesktopPreview() {
    EchoListTheme {
        BrowserScreen(
            browserUiState = browserPreviewState,
            onLogout = { }
        )
    }
}