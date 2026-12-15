package net.onefivefour.echolist.feature.browser.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.desktop.DesktopBrowserNavigation
import net.onefivefour.echolist.feature.browser.ui.phone.PhoneBrowserNavigation

object MainNavigationFeature {
    enum class Destination {
        Browse,
        Due,
        Reminders
    }

    @Composable
    operator fun invoke(
        selectedDestination: Destination,
        onDestinationClick: (Destination) -> Unit,
        content: @Composable () -> Unit
    ) {
        val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
            .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
        MainNavigation(
            selectedDestination = selectedDestination,
            onDestinationClick = onDestinationClick,
            isDesktop = isDesktop,
            content = content
        )
    }
}

@Composable
internal fun MainNavigation(
    selectedDestination: MainNavigationFeature.Destination,
    onDestinationClick: (MainNavigationFeature.Destination) -> Unit,
    isDesktop: Boolean,
    modifier: Modifier = Modifier,
    browserUiState: BrowserUiState? = null,
    createItemCallbacks: CreateItemCallbacks? = null,
    onFolderClick: (String) -> Unit = {},
    content: @Composable () -> Unit
) {
    BrowserNavigationScaffold(
        isDesktop = isDesktop,
        modifier = modifier,
        navigation = {
            when {
                isDesktop -> {
                    DesktopBrowserNavigation(
                        browserUiState = browserUiState,
                        selectedDestination = selectedDestination,
                        onDestinationClick = onDestinationClick,
                        onFolderClick = onFolderClick
                    )
                }
                else -> {
                    PhoneBrowserNavigation(
                        createItemCallbacks = createItemCallbacks,
                        selectedDestination = selectedDestination,
                        onDestinationClick = onDestinationClick
                    )
                }
            }
        },
        content = content
    )
}
