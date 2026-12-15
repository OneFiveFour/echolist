package net.onefivefour.echolist.feature.browser.ui

import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.desktop.DesktopBrowserNavigation
import net.onefivefour.echolist.feature.browser.ui.phone.PhoneBrowserNavigation

@Composable
fun DueNavigationFeature(
    onBrowse: () -> Unit,
    navToRemindersSummary: () -> Unit,
    content: @Composable () -> Unit
) {
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    BrowserNavigationScaffold(
        isDesktop = isDesktop,
        navigation = {
            if (isDesktop) {
                DesktopBrowserNavigation(
                    browserUiState = null,
                    navToTasksSummary = {},
                    navToRemindersSummary = navToRemindersSummary,
                    onBrowse = onBrowse,
                    isDueSelected = true
                )
            } else {
                PhoneBrowserNavigation(
                    createItemCallbacks = null,
                    navToTasksSummary = {},
                    navToRemindersSummary = navToRemindersSummary,
                    onBrowse = onBrowse,
                    isDueSelected = true
                )
            }
        },
        content = content
    )
}
