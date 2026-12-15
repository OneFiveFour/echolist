package net.onefivefour.echolist.feature.browser.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewDesktopLightDark
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.BrowserUiState
import net.onefivefour.echolist.feature.browser.ui.browserPreviewState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width

@Composable
internal fun DesktopBrowserNavigation(
    browserUiState: BrowserUiState?,
    selectedDestination: Destination,
    onDestinationClick: (Destination) -> Unit,
    onFolderClick: (String) -> Unit = {}
) {
    Row {
        DesktopNavRail(
            colors = EchoListTheme.materialColors,
            selectedDestination = selectedDestination,
            onDestinationClick = onDestinationClick
        ) {
            if (browserUiState != null) {
                DesktopBreadcrumbs(breadcrumbs = browserUiState.breadcrumbs, onFolderClick = onFolderClick)
            }
        }
        Box(
            Modifier
                .width(EchoListTheme.dimensions.borderWidth)
                .fillMaxHeight()
                .background(EchoListTheme.materialColors.outlineVariant)
        )
    }
}

@PreviewDesktopLightDark
@Composable
private fun DesktopBrowserNavigationPreview() {
    EchoListTheme {
        DesktopBrowserNavigation(
            browserUiState = browserPreviewState,
            selectedDestination = Destination.Browse,
            onDestinationClick = {},
            onFolderClick = {}
        )
    }
}